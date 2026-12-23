"use client";

import { useEffect, useState } from "react";
import { getExpenses, addExpense, updateExpense, deleteExpense } from "@/lib/api";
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

/** مجموع المصروفات (نجمع بالهللات عشان نتفادى أخطاء الكسور) */
function sumAmounts(items) {
  const halalas = items.reduce((sum, item) => sum + Math.round(Number(item.amount) * 100), 0);
  return halalas / 100;
}

/**
 * مصروفات الفترة: قائمة، وزر إضافة يفتح نموذج فيه السعر والوصف.
 * onTotalChange يبلّغ الصفحة الرئيسية بالمجموع عشان تجمعه مع إجمالي الفترة.
 */
export default function ExpensesBox({ periodStart, onTotalChange }) {
  const [items, setItems] = useState(null); // null = لسه ما تحمّلت
  const [loadError, setLoadError] = useState("");

  // النموذج: null = مغلق، "new" = إضافة، رقم = تعديل هذا المصروف
  const [editing, setEditing] = useState(null);
  const [amount, setAmount] = useState("");
  const [description, setDescription] = useState("");
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");

  const [confirmingId, setConfirmingId] = useState(null);

  const total = items === null ? null : sumAmounts(items);

  async function load() {
    setLoadError("");
    try {
      const list = await getExpenses(periodStart);
      if (!Array.isArray(list)) throw new Error("رد غير متوقع");
      setItems(list);
    } catch (e) {
      setLoadError("تعذّر تحميل المصروفات");
    }
  }

  useEffect(() => {
    if (periodStart) load();
  }, [periodStart]);

  useEffect(() => {
    onTotalChange(total);
  }, [total]);

  function openForm(item) {
    setEditing(item ? item.id : "new");
    setAmount(item ? String(item.amount) : "");
    setDescription(item ? item.description : "");
    setConfirmingId(null);
    setError("");
  }

  async function handleSubmit(event) {
    event.preventDefault();

    if (!(Number(amount) > 0)) {
      setError("اكتب السعر");
      return;
    }
    if (!description.trim()) {
      setError("اكتب وصف المصروف");
      return;
    }

    setSaving(true);
    setError("");
    try {
      if (editing === "new") {
        const added = await addExpense(periodStart, amount, description);
        setItems((list) => [...list, added]);
      } else {
        const updated = await updateExpense(editing, periodStart, amount, description);
        setItems((list) => list.map((item) => (item.id === updated.id ? updated : item)));
      }
      setEditing(null);
    } catch (e) {
      setError(e.message);
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(id) {
    setSaving(true);
    setError("");
    try {
      await deleteExpense(id);
      setItems((list) => list.filter((item) => item.id !== id));
      setConfirmingId(null);
    } catch (e) {
      setError(e.message);
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className={styles.box}>
      <div className={styles.header}>
        <div>
          <h2>المصروفات</h2>
          {periodStart ? (
            <span className={styles.total}>
              {total === null ? "…" : formatMoney(total)} <small>ريال</small>
            </span>
          ) : (
            <span className={styles.hint}>اختر فترة محددة عشان تظهر مصروفاتها</span>
          )}
        </div>
        {items !== null && editing === null && (
          <button type="button" onClick={() => openForm(null)}>
            إضافة
          </button>
        )}
      </div>

      {loadError && (
        <div className={styles.error} role="alert">
          {loadError}{" "}
          <button type="button" className="secondary small" onClick={load}>
            إعادة المحاولة
          </button>
        </div>
      )}

      {editing !== null && (
        <form className={styles.form} onSubmit={handleSubmit}>
          <div className={styles.amountField}>
            <label htmlFor="expense-amount">السعر (ريال)</label>
            <input
              id="expense-amount"
              type="text"
              inputMode="decimal"
              autoComplete="off"
              autoFocus
              value={amount}
              onChange={(event) => setAmount(toNumberText(event.target.value))}
            />
          </div>
          <div className={styles.textField}>
            <label htmlFor="expense-text">الوصف</label>
            <input
              id="expense-text"
              type="text"
              maxLength={200}
              placeholder="مثال: فاتورة الكهرباء"
              value={description}
              onChange={(event) => setDescription(event.target.value)}
            />
          </div>
          <div className={styles.actions}>
            <button type="submit" disabled={saving}>
              {saving ? "جاري الحفظ..." : "حفظ"}
            </button>
            <button
              type="button"
              className="secondary"
              disabled={saving}
              onClick={() => {
                setEditing(null);
                setError("");
              }}
            >
              إلغاء
            </button>
          </div>
        </form>
      )}

      {error && <div className={styles.error} role="alert">{error}</div>}

      {items !== null && items.length > 0 && (
        <ul className={styles.list}>
          {items.map((item) => (
            <li key={item.id}>
              <span className={styles.description}>{item.description}</span>
              <span className={styles.amount}>
                {formatMoney(item.amount)} <small>ريال</small>
              </span>
              <span className={styles.actions}>
                {confirmingId === item.id ? (
                  <>
                    <button
                      type="button"
                      className="danger small"
                      disabled={saving}
                      onClick={() => handleDelete(item.id)}
                    >
                      تأكيد الحذف
                    </button>
                    <button
                      type="button"
                      className="secondary small"
                      onClick={() => setConfirmingId(null)}
                    >
                      إلغاء
                    </button>
                  </>
                ) : (
                  editing === null && (
                    <>
                      <button
                        type="button"
                        className="secondary small"
                        onClick={() => openForm(item)}
                      >
                        تعديل
                      </button>
                      <button
                        type="button"
                        className="secondary small"
                        onClick={() => setConfirmingId(item.id)}
                      >
                        حذف
                      </button>
                    </>
                  )
                )}
              </span>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
