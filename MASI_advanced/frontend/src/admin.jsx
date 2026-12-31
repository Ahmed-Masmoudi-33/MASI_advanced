import { useCallback } from "react";
import { Api, list } from "./api.js";
import { fullName, requiredId, useScreen, Feedback, Field, Select, Button, Table, useForm } from "./shared.jsx";

const peopleFields = [
  ["nom", "Nom"], ["prenom", "Prénom"], ["email", "Email", "email"]
];
const companyFields = [
  ["nom", "Nom"], ["adresse", "Adresse"], ["telephone", "Téléphone"], ["email", "Email", "email"]
];
export function PeoplePage({ kind }) {
  const companies = kind === "entreprises";
  const endpoint = "/api/" + kind;
  const title = companies ? "Entreprises" : kind === "etudiants" ? "Étudiants" : "Enseignants";
  const fields = companies ? companyFields : peopleFields;
  const load = useCallback(() => list(endpoint), [endpoint]);
  const screen = useScreen(load);
  const form = useForm({ id: "", ...Object.fromEntries(fields.map(([id]) => [id, ""])) });
  const payload = () => Object.fromEntries(fields.map(([id]) => [id, form.form[id]]));
  const edit = p => form.setForm({ id: String(p.id), ...Object.fromEntries(fields.map(([k]) => [k, p[k] ?? ""])) });
  const save = () => screen.mutate(() => form.form.id ? Api.put(endpoint + "/" + form.form.id, payload()) : Api.post(endpoint, payload()),
    companies ? "Entreprise enregistrée." : "Enregistré.", form.reset);
  const remove = p => screen.mutate(() => Api.del(endpoint + "/" + p.id), companies ? "Entreprise supprimée." : "Supprimé.",
    () => { if (form.form.id === String(p.id)) form.reset(); });
  return <>
    <Feedback message={screen.message}/>
    {companies ? <h1>{title}</h1> : <div className="toolbar"><h1>{title}</h1></div>}
    <div className="panel form-grid">
      {!companies && <h2>Ajouter / modifier</h2>}
      <input id="edit-id" type="hidden" value={form.form.id} readOnly/>
      {fields.map(([id,label,type]) => <Field key={id} id={id} label={label} type={type} {...form.bind(id)}/>)}
      <div className="actions">
        <Button id="btn-save" disabled={screen.disabled} onClick={save}>Enregistrer</Button>
        <Button id="btn-reset" variant="btn-secondary" disabled={screen.busy} onClick={form.reset}>Nouveau</Button>
      </div>
      {!companies && <p className="muted">Un compte est créé automatiquement (mot de passe initial : ChangeMe123!).</p>}
    </div>
    <Table id="table-body" headers={companies ? ["ID","Nom","Adresse","Tél","Email",""] : ["ID","Nom","Prénom","Email",""]}
      items={screen.data ?? []} screen={screen} cells={p => [p.id, ...fields.map(([k])=>p[k]), [
        <Button key="edit" variant="btn-secondary" disabled={screen.disabled} onClick={()=>edit(p)}>Éditer</Button>,
        <Button key="delete" variant="btn-danger" disabled={screen.disabled} onClick={()=>remove(p)}>Supprimer</Button>
      ]]}/>
  </>;
}

const stageInitial = { id:"", sujet:"", description:"", annee:"2026-2027", debut:"", fin:"", statut:"PLANIFIE", etudiantId:"", enseignantId:"", entrepriseId:"" };
const loadStages = async () => {
  const [stages, students, teachers, companies] = await Promise.all([
    list("/api/stages"), list("/api/etudiants"), list("/api/enseignants"), list("/api/entreprises")
  ]);
  return { stages, students, teachers, companies };
};
export function StagesPage() {
  const screen = useScreen(loadStages);
  const f = useForm(stageInitial);
  const a = useForm({ stage:"", teacher:"" });
  const { stages, students, teachers, companies } = screen.data ?? { stages:[], students:[], teachers:[], companies:[] };
  const selectProps = { loading:screen.loading, failed: !screen.ready && !screen.data };
  function edit(s) {
    f.setForm({ id:String(s.id), sujet:s.sujet??"", description:s.description??"", annee:s.anneeUniversitaire??"",
      debut:s.dateDebut??"", fin:s.dateFin??"", statut:s.statut, etudiantId:String(s.etudiant.id),
      enseignantId:String(s.enseignant.id), entrepriseId:String(s.entreprise.id) });
  }
  const save = () => screen.mutate(() => {
    const v = f.form;
    const body = { sujet:v.sujet, description:v.description, anneeUniversitaire:v.annee, dateDebut:v.debut,
      dateFin:v.fin, statut:v.statut, etudiantId:requiredId(v.etudiantId), enseignantId:requiredId(v.enseignantId),
      entrepriseId:requiredId(v.entrepriseId) };
    return v.id ? Api.put("/api/stages/" + v.id, body) : Api.post("/api/stages", body);
  }, "Stage enregistré.", f.reset);
  const assign = () => screen.mutate(() => Api.patch("/api/stages/" + requiredId(a.form.stage) + "/enseignant",
    { enseignantId:requiredId(a.form.teacher) }), "Affectation effectuée.", () => {
      if (f.form.id === a.form.stage) f.reset();
    });
  const remove = s => screen.mutate(() => Api.del("/api/stages/" + s.id), "Stage supprimé.", () => {
    if (f.form.id === String(s.id)) f.reset();
    if (a.form.stage === String(s.id)) a.set("stage","");
  });
  return <>
    <Feedback message={screen.message}/>
    <h1>Stages</h1>
    <div className="panel form-grid">
      <h2>Créer / modifier un stage</h2><input type="hidden" id="edit-id" value={f.form.id} readOnly/>
      <Field label="Sujet" id="sujet" {...f.bind("sujet")}/>
      <Field label="Description" id="description" type="textarea" {...f.bind("description")}/>
      <Field label="Année universitaire" id="annee" {...f.bind("annee")}/>
      <Field label="Début" id="debut" type="date" {...f.bind("debut")}/>
      <Field label="Fin" id="fin" type="date" {...f.bind("fin")}/>
      <Select label="Statut" id="statut" items={["PLANIFIE","EN_COURS","TERMINE","ANNULE"]} placeholder={false} {...f.bind("statut")}/>
      <Select label="Étudiant" id="etudiantId" items={students} itemLabel={fullName} {...selectProps} {...f.bind("etudiantId")}/>
      <Select label="Enseignant" id="enseignantId" items={teachers} itemLabel={fullName} {...selectProps} {...f.bind("enseignantId")}/>
      <Select label="Entreprise" id="entrepriseId" items={companies} itemLabel={e=>e.nom} {...selectProps} {...f.bind("entrepriseId")}/>
      <div className="actions"><Button id="btn-save" onClick={save} disabled={screen.disabled}>Enregistrer</Button>
        <Button id="btn-reset" variant="btn-secondary" onClick={f.reset} disabled={screen.busy}>Nouveau</Button></div>
    </div>
    <div className="panel form-grid">
      <h2>Affecter un enseignant</h2>
      <Select id="aff-stage" label="Stage" items={stages} itemLabel={s=>"#"+s.id+" "+s.sujet} {...selectProps} {...a.bind("stage")}/>
      <Select id="aff-enseignant" label="Enseignant" items={teachers} itemLabel={fullName} {...selectProps} {...a.bind("teacher")}/>
      <Button id="btn-affect" onClick={assign} disabled={screen.disabled}>Affecter</Button>
    </div>
    <Table id="table-body" headers={["ID","Sujet","Statut","Étudiant","Enseignant","Entreprise",""]} items={stages} screen={screen}
      cells={s=>[s.id,s.sujet,s.statut,fullName(s.etudiant),fullName(s.enseignant),s.entreprise?.nom,[
        <Button key="edit" variant="btn-secondary" disabled={screen.disabled} onClick={()=>edit(s)}>Éditer</Button>,
        <Button key="delete" variant="btn-danger" disabled={screen.disabled} onClick={()=>remove(s)}>Supprimer</Button>
      ]]}/>
  </>;
}
