const micButton = document.getElementById("micButton");
const micText = document.getElementById("micText");
const pulse = document.getElementById("pulse");
const liveSpeech = document.getElementById("liveSpeech");
const entryList = document.getElementById("entryList");
const manualText = document.getElementById("manualText");
const manualAmount = document.getElementById("manualAmount");
const manualType = document.getElementById("manualType");
const addEntry = document.getElementById("addEntry");
const incomeDisplay = document.getElementById("income");
const expenseDisplay = document.getElementById("expense");
const balanceDisplay = document.getElementById("balance");
const progressBar = document.getElementById("progressBar");
const donutFill = document.getElementById("donutFill");
const expenseRatio = document.getElementById("expenseRatio");
const insightMessage = document.getElementById("insightMessage");
const speechStatus = document.getElementById("speechStatus");
const filters = document.querySelectorAll(".filter");
const chips = document.querySelectorAll(".chip");

const currencyFormatter = new Intl.NumberFormat("zh-TW", {
  style: "currency",
  currency: "TWD",
  maximumFractionDigits: 0,
});

const isStorageAvailable = () => {
  if (typeof localStorage === "undefined") return false;
  try {
    const testKey = "__voice_ledger_test__";
    localStorage.setItem(testKey, "1");
    localStorage.removeItem(testKey);
    return true;
  } catch (error) {
    return false;
  }
};

const loadEntries = () => {
  if (!isStorageAvailable()) {
    if (speechStatus) {
      speechStatus.textContent =
        "瀏覽器儲存不可用，資料僅會保留在目前頁面。";
    }
    return [];
  }
  try {
    const raw = localStorage.getItem("entries");
    return raw ? JSON.parse(raw) : [];
  } catch (error) {
    return [];
  }
};

const saveEntries = () => {
  if (!isStorageAvailable()) return;
  try {
    localStorage.setItem("entries", JSON.stringify(entries));
  } catch (error) {
    if (speechStatus) {
      speechStatus.textContent =
        "無法儲存到瀏覽器，資料將只保留在此頁面。";
    }
  }
};

let entries = loadEntries();
let activeFilter = "all";
let recognition;
let listening = false;

const SpeechRecognition =
  window.SpeechRecognition || window.webkitSpeechRecognition;
const isSpeechSupported = Boolean(SpeechRecognition);
const canUseSpeech = isSpeechSupported && window.isSecureContext;

if (canUseSpeech) {
  recognition = new SpeechRecognition();
  recognition.lang = "zh-TW";
  recognition.continuous = false;
  recognition.interimResults = true;

  recognition.onstart = () => {
    listening = true;
    micText.textContent = "正在聆聽";
    pulse.classList.add("active");
  };

  recognition.onresult = (event) => {
    const transcript = Array.from(event.results)
      .map((result) => result[0].transcript)
      .join("");
    liveSpeech.textContent = transcript || "我有在聽～";

    if (event.results[0].isFinal) {
      const parsed = parseSpeech(transcript);
      if (parsed) {
        addEntryItem(parsed);
        liveSpeech.textContent = `已加入：${parsed.note} ${parsed.amount} 元`;
      } else {
        liveSpeech.textContent = "還沒抓到金額，再試一次吧！";
      }
    }
  };

  recognition.onerror = () => {
    liveSpeech.textContent = "語音辨識出錯了，可以改用手動輸入。";
  };

  recognition.onend = () => {
    listening = false;
    micText.textContent = "點擊開始";
    pulse.classList.remove("active");
  };
} else {
  micButton.disabled = true;
  micText.textContent = "不可用";
  if (!isSpeechSupported) {
    liveSpeech.textContent = "此瀏覽器不支援語音辨識，請使用手動輸入。";
    speechStatus.textContent = "可改用下方手動輸入或點選範例。";
  } else {
    liveSpeech.textContent = "語音辨識需要 HTTPS 或 localhost 才能使用。";
    speechStatus.textContent = "目前為非安全環境，已切換成手動模式。";
  }
}

const parseSpeech = (text) => {
  if (!text) return null;
  const amountMatch = text.match(/(\d[\d,]*)(?=\s*元?)/);
  if (!amountMatch) return null;
  const amount = Number(amountMatch[1].replace(/,/g, ""));
  const isIncome = /收入|進帳|收到|薪水|入帳/.test(text);
  const isExpense = /支出|花|買|付款|支付/.test(text);
  const type = isIncome && !isExpense ? "income" : "expense";

  const note = text
    .replace(amountMatch[0], "")
    .replace(/元/g, "")
    .trim();

  return {
    id: Date.now(),
    note: note || (type === "income" ? "收入" : "支出"),
    amount,
    type,
    time: new Date().toLocaleTimeString("zh-TW", {
      hour: "2-digit",
      minute: "2-digit",
    }),
  };
};

const updateSummary = () => {
  const income = entries
    .filter((entry) => entry.type === "income")
    .reduce((sum, entry) => sum + entry.amount, 0);
  const expense = entries
    .filter((entry) => entry.type === "expense")
    .reduce((sum, entry) => sum + entry.amount, 0);
  const balance = income - expense;

  incomeDisplay.textContent = currencyFormatter.format(income);
  expenseDisplay.textContent = currencyFormatter.format(expense);
  balanceDisplay.textContent = currencyFormatter.format(balance);

  const total = income + expense || 1;
  const expensePercent = Math.round((expense / total) * 100);
  progressBar.style.width = `${expensePercent}%`;

  const circumference = 289;
  const offset = circumference - (expensePercent / 100) * circumference;
  donutFill.style.strokeDashoffset = `${offset}`;
  expenseRatio.textContent = `${expensePercent}%`;

  if (expensePercent < 35) {
    insightMessage.textContent = "今天的支出還很乖，繼續保持！";
  } else if (expensePercent < 70) {
    insightMessage.textContent = "支出稍微活躍，記得留點甜甜的。";
  } else {
    insightMessage.textContent = "支出超級熱鬧，該給錢包抱抱了。";
  }

  saveEntries();
};

const renderEntries = () => {
  entryList.innerHTML = "";
  const filtered = entries.filter((entry) => {
    if (activeFilter === "all") return true;
    return entry.type === activeFilter;
  });

  filtered
    .sort((a, b) => b.id - a.id)
    .forEach((entry) => {
      const item = document.createElement("div");
      item.className = `entry ${entry.type}`;
      item.innerHTML = `
        <div>
          <p class="title">${entry.note}</p>
          <small>${entry.time}</small>
        </div>
        <div class="amount ${entry.type}">
          ${entry.type === "income" ? "+" : "-"}${currencyFormatter.format(
        entry.amount
      )}
        </div>
      `;
      entryList.appendChild(item);
    });

  if (filtered.length === 0) {
    const empty = document.createElement("div");
    empty.className = "entry";
    empty.innerHTML = `
      <div>
        <p class="title">還沒有記錄</p>
        <small>點擊麥克風開始語音記帳</small>
      </div>
      <div class="amount expense">$0</div>
    `;
    entryList.appendChild(empty);
  }
};

const addEntryItem = (entry) => {
  entries.push(entry);
  updateSummary();
  renderEntries();
};

const addManualEntry = () => {
  const amountValue = Number(manualAmount.value);
  if (!amountValue) {
    liveSpeech.textContent = "請先輸入金額再加入記帳！";
    return;
  }
  const entry = {
    id: Date.now(),
    note: manualText.value || "手動記帳",
    amount: amountValue,
    type: manualType.value,
    time: new Date().toLocaleTimeString("zh-TW", {
      hour: "2-digit",
      minute: "2-digit",
    }),
  };
  manualText.value = "";
  manualAmount.value = "";
  addEntryItem(entry);
};

micButton.addEventListener("click", () => {
  if (!recognition) return;
  if (listening) {
    recognition.stop();
  } else {
    recognition.start();
  }
});

addEntry.addEventListener("click", addManualEntry);

[manualText, manualAmount].forEach((input) => {
  input.addEventListener("keydown", (event) => {
    if (event.key === "Enter") {
      addManualEntry();
    }
  });
});

filters.forEach((filter) => {
  filter.addEventListener("click", () => {
    filters.forEach((btn) => btn.classList.remove("active"));
    filter.classList.add("active");
    activeFilter = filter.dataset.filter;
    renderEntries();
  });
});

chips.forEach((chip) => {
  chip.addEventListener("click", () => {
    const text = chip.dataset.demo;
    liveSpeech.textContent = text;
    const parsed = parseSpeech(text);
    if (parsed) {
      addEntryItem(parsed);
    }
  });
});

updateSummary();
renderEntries();
