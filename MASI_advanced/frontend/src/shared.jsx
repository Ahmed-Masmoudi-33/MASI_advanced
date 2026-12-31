import { useEffect, useRef, useState } from "react";
import { createPortal } from "react-dom";

export const reunionStatusLabel = value => ({
  EN_ATTENTE: "En attente de réponse",
  ACCEPTEE: "Acceptée",
  REFUSEE: "Refusée"
})[value] ?? "Statut indisponible";
export const reunionDate = value => value ? value.replace("T", " ").slice(0,16) : "—";

export const fullName = p => [p?.prenom, p?.nom].filter(Boolean).join(" ");
export function requiredId(value) {
  const id = Number(value);
  if (!Number.isSafeInteger(id) || id <= 0) throw new Error("Sélectionnez une référence valide.");
  return id;
}
export function safeLink(value) {
  try {
    const url = new URL(value);
    return ["http:", "https:"].includes(url.protocol) ? url.href : null;
  } catch { return null; }
}
export function Link({ value }) {
  const href = safeLink(value);
  return href ? <a href={href} target="_blank" rel="noopener noreferrer">{value}</a> : value ?? "";
}

// Le chargement et chaque mutation alimentent exclusivement l'état React.
// Aucune lecture du DOM pour les valeurs de formulaire, ni rechargement de page.
export function useScreen(load) {
  const [data, setData] = useState(null);
  const [ready, setReady] = useState(false);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState(null);
  const lock = useRef(false);
  useEffect(() => {
    let active = true;
    setLoading(true);
    setReady(false);
    load().then(value => {
      if (active) { setData(value); setReady(true); }
    }).catch(error => {
      if (active) setMessage({ error: true, text: "Chargement impossible : " + error.message });
    }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [load]);
  async function mutate(write, success, reset = () => {}) {
    if (lock.current || !ready) return;
    lock.current = true;
    setBusy(true);
    setMessage(null);
    let saved = false;
    try {
      await write();
      saved = true;
      reset();
      setData(await load());
      setMessage({ error: false, text: success });
    } catch (error) {
      if (saved) {
        setReady(false);
        setMessage({ error: true, text: success + " Actualisation impossible : " + error.message
          + " (actualisez la page avant toute nouvelle opération)." });
      } else {
        setMessage({ error: true, text: error.message });
      }
    } finally {
      lock.current = false;
      setBusy(false);
    }
  }
  return { data, ready, loading, busy, message, mutate, disabled: !ready || busy };
}
export function Feedback({ message }) {
  const host = document.getElementById("react-feedback");
  if (!message) return null;
  const node = <div id="msg" role={message.error ? "alert" : "status"} className={"flash " + (message.error ? "flash-error" : "flash-ok")}>{message.text}</div>;
  return host ? createPortal(node, host) : node;
}
export function Field({ label, id, value, onChange, type = "text", placeholder }) {
  return <label>{label}{type === "textarea"
    ? <textarea id={id} value={value ?? ""} onChange={e => onChange(e.target.value)} />
    : <input id={id} type={type} value={value ?? ""} onChange={e => onChange(e.target.value)} placeholder={placeholder} />}
  </label>;
}
export function Select({ label, id, value, onChange, items, itemLabel, loading = false, failed = false, placeholder = true }) {
  return <label>{label}<select id={id} value={value ?? ""} onChange={e => onChange(e.target.value)}>
    {placeholder && <option value="">{loading ? "Chargement…" : failed ? "Chargement impossible" : "Sélectionner…"}</option>}
    {items.map(item => <option key={item.id ?? item} value={String(item.id ?? item)}>{itemLabel ? itemLabel(item) : item}</option>)}
  </select></label>;
}
export function Button({ id, onClick, disabled, variant = "", children }) {
  return <button id={id} type="button" className={"btn" + (variant ? " " + variant : "")} disabled={disabled} onClick={onClick}>{children}</button>;
}
export function Table({ id, headers, items, screen, cells }) {
  return <table><thead><tr>{headers.map((h, i) => <th key={i}>{h}</th>)}</tr></thead>
    <tbody id={id}>
      {items.length ? items.map(item => <tr key={item.id}>{cells(item).map((cell, index) =>
        Array.isArray(cell) ? <td key={index} className="actions">{cell}</td> : <td key={index}>{cell ?? ""}</td>
      )}</tr>) : <tr><td colSpan={headers.length} className="muted">
        {screen.loading ? "Chargement…" : !screen.ready && !screen.data ? "Chargement impossible" : "Aucun résultat."}
      </td></tr>}
    </tbody></table>;
}
export function useForm(initial) {
  const [form, setForm] = useState(initial);
  const set = (key, value) => setForm(previous => ({ ...previous, [key]: value }));
  const bind = key => ({ value: form[key], onChange: value => set(key, value) });
  const reset = () => setForm(initial);
  return { form, set, bind, reset, setForm };
}
