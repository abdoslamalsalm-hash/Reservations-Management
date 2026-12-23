"use client";

import { useEffect, useState } from "react";
import { getExpense, saveExpense } from "@/lib/api";
import { formatMoney } from "@/lib/format";
import styles from "./ExpensesBox.module.css";

/** يحوّل الأرقام العربية إلى إنجليزية ويشيل أي شي غير الأرقام والفاصلة العشرية */
function toNumberText(text) {
  return text
    .replace(/[٠-٩]/g, (digit) => "٠١٢٣٤٥٦٧٨٩".indexOf(digit))
    .replace(/٫/g, ".")
    .replace(/[^0-9.]/g, "")
    .replace(/^(\d{0,10})(\.\d{0,2})?.*$/, "$1$2");
}

/** مصروفات الفترة المختارة + الصافي بعد خصمها من الإيرادات */
export default function ExpensesBox({ periodStart, revenue }) {
  const [input, setInput] = useState("");
  const [saved, setSaved] = useState(null); // null = لسه ما انحمّل
  const [saving, setSaving] = useState(false);
  const [done, setDone] = useState(false);
  const [error, setError] = useState("");

  async function load() {
    setError("");
    try {
      const data = await getExpense(periodStart);
      const amount = Number(data.amount);
      setSaved(amount);
      setInput(amount === 0 ? "" : String(amount));
    } catch (e) {
      setError("تعذّر تحميل المصروفات");
    }
  }

  useEffect(() => {
    load();
  }, [periodStart]);

  async function handleSubmit(event) {
    event.preventDefault();
    setSaving(true);
    setDone(false);
    setError("");
    try {
      const data = await saveExpense(periodStart, Number(input) || 0);
      setSaved(Number(data.amount));
      setDone(true);
    } catch (e) {
      setError(e.message);
    } finally {
      setSaving(false);
    }
  }

  const net = saved === null ? null : Number(revenue) - saved;

  return (
    <div className={styles.box}>
      <form className={styles.form} onSubmit={handleSubmit}>
        <label htmlFor="expenses">مصروفات الفترة (ريال)</label>
        <div className={styles.row}>
          <input
            id="expenses"
            type="text"
            inputMode="decimal"
            placeholder="0"
            value={input}
            disabled={saved === null}
            onChange={(event) => {
              setInput(toNumberText(event.target.value));
              setDone(false);
            }}
          />
          <button type="submit" disabled={saved === null || saving}>
            {saving ? "جاري الحفظ..." : "حفظ"}
          </button>
        </div>
        {done && <span className={styles.done} role="status">تم الحفظ</span>}
        {error && (
          <span className={styles.error} role="alert">
            {error}{" "}
            {saved === null && (
              <button type="button" className="secondary small" onClick={load}>
                إعادة المحاولة
              </button>
            )}
          </span>
        )}
      </form>

      <div className={styles.net}>
        <span>الصافي بعد المصروفات</span>
        <strong className={net < 0 ? styles.negative : ""}>
          {net === null ? "…" : <><bdi dir="ltr">{formatMoney(net)}</bdi> ريال</>}
        </strong>
      </div>
    </div>
  );
}
