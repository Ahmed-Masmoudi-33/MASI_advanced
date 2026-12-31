import { useCallback, useState } from "react";
import { Api, list } from "./api.js";
import { useScreen, useForm, Feedback, Field, Select, Button, Table, Link, requiredId, reunionStatusLabel, reunionDate } from "./shared.jsx";

const loadReunions = async () => {
  const [stages, reunions] = await Promise.all([list("/api/stages"), list("/api/reunions")]);
  return {stages, reunions};
};
const loadObservations = async () => {
  const [stages, observations] = await Promise.all([list("/api/stages"), list("/api/observations")]);
  return {stages, observations};
};
const loadValidations = async () => {
  const [stages, avancements, livrables] = await Promise.all([list("/api/stages"),list("/api/avancements"),list("/api/livrables")]);
  return {stages,avancements,livrables};
};
const titleOf = (stages, row) => stages.find(s=>s.id===row.stageId)?.sujet ?? "#"+row.stageId;
export function ReunionsPage() {
  const [revision, setRevision] = useState(0);
  const load = useCallback(()=>loadReunions(),[revision]);
  const screen = useScreen(load);
  const f = useForm({stageId:"",dateHeure:"",compteRendu:""});
  const {stages,reunions} = screen.data ?? {stages:[],reunions:[]};
  const save = () => screen.mutate(() => {
    const date = f.form.dateHeure;
    return Api.post("/api/reunions", {stageId:requiredId(f.form.stageId),dateHeure:date.length===16?date+":00":date,compteRendu:f.form.compteRendu});
  }, "Réunion créée. Invitation disponible pour l’étudiant.", () => f.setForm(previous=>({...previous,dateHeure:"",compteRendu:""})));
  return <>
    <Feedback message={screen.message}/><h1>Réunions de suivi</h1>
    <p className="lead">Proposez une réunion et consultez la réponse de l’étudiant.</p>
    <div className="panel form-grid">
      <Select label="Stage" id="stageId" items={stages} itemLabel={s=>s.sujet} loading={screen.loading} failed={!screen.ready&&!screen.data} {...f.bind("stageId")}/>
      <Field label="Date et heure" id="dateHeure" type="datetime-local" {...f.bind("dateHeure")}/>
      <Field label="Compte-rendu" id="compteRendu" type="textarea" {...f.bind("compteRendu")}/>
      <Button id="btn-save" disabled={screen.disabled} onClick={save}>Confirmer et inviter</Button>
    </div>
    <div className="actions">
      <Button id="btn-refresh-reunions" variant="btn-secondary" disabled={screen.loading||screen.busy}
        onClick={()=>setRevision(v=>v+1)}>Actualiser les réponses</Button>
    </div>
    <Table id="reunions-body" headers={["Date","Stage","Compte-rendu","Réponse étudiant","Répondu le",""]} items={reunions} screen={screen} cells={r=>[
      reunionDate(r.dateHeure),titleOf(stages,r),r.compteRendu,reunionStatusLabel(r.reponseEtudiant),
      reunionDate(r.dateReponseEtudiant),[<Button key="delete" variant="btn-danger" disabled={screen.disabled}
        onClick={()=>screen.mutate(()=>Api.del("/api/reunions/"+r.id),"Réunion supprimée.")}>Supprimer</Button>]
    ]}/>
  </>;
}
export function ObservationsPage() {
  const screen = useScreen(loadObservations);
  const f = useForm({stageId:"",dateObservation:"",contenu:""});
  const {stages,observations} = screen.data ?? {stages:[],observations:[]};
  const save = () => screen.mutate(() => Api.post("/api/observations",{...f.form,stageId:requiredId(f.form.stageId)}),
    "Observation ajoutée.",()=>f.setForm(previous=>({...previous,dateObservation:"",contenu:""})));
  return <>
    <Feedback message={screen.message}/><h1>Observations et recommandations</h1>
    <div className="panel form-grid">
      <Select label="Stage" id="stageId" items={stages} itemLabel={s=>s.sujet} loading={screen.loading} failed={!screen.ready&&!screen.data} {...f.bind("stageId")}/>
      <Field label="Date" id="dateObservation" type="date" {...f.bind("dateObservation")}/>
      <Field label="Contenu" id="contenu" type="textarea" {...f.bind("contenu")}/>
      <Button id="btn-save" disabled={screen.disabled} onClick={save}>Ajouter</Button>
    </div>
    <Table id="observations-body" headers={["Date","Stage","Contenu"]} items={observations} screen={screen}
      cells={o=>[o.dateObservation,titleOf(stages,o),o.contenu]}/>
  </>;
}
export function ValidationsPage() {
  const screen = useScreen(loadValidations);
  const {stages,avancements,livrables} = screen.data ?? {stages:[],avancements:[],livrables:[]};
  const validate = (resource,id,message) => screen.mutate(()=>Api.patch("/api/"+resource+"/"+id+"/validation"),message);
  return <>
    <Feedback message={screen.message}/><h1>Validations</h1>
    <p className="lead">Validez les avancements et les livrables déposés par vos étudiants.</p>
    <h2>Avancements</h2>
    <Table id="avancements-body" headers={["Date","Stage","Description","Statut",""]} items={avancements} screen={screen}
      cells={r=>[r.dateDeclaration,titleOf(stages,r),r.description,r.statut,r.statut==="TERMINE"?"":[
        <Button key="validation" disabled={screen.disabled} onClick={()=>validate("avancements",r.id,"Avancement validé.")}>Valider</Button>
      ]]}/>
    <h2 style={{marginTop:"1.5rem"}}>Livrables</h2>
    <Table id="livrables-body" headers={["Date","Stage","Titre","Lien","Statut",""]} items={livrables} screen={screen}
      cells={r=>[r.dateDepot,titleOf(stages,r),r.titre,<Link value={r.lien}/>,r.statut,r.statut==="VALIDE"?"":[
        <Button key="validation" disabled={screen.disabled} onClick={()=>validate("livrables",r.id,"Livrable validé.")}>Valider</Button>
      ]]}/>
  </>;
}
