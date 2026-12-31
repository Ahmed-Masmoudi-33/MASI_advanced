import { useCallback, useState } from "react";
import { Api, list } from "./api.js";
import { useScreen, useForm, Feedback, Field, Select, Button, Table, Link, reunionStatusLabel, reunionDate } from "./shared.jsx";

export function StudentPage({ stageId }) {
  const [revision, setRevision] = useState(0);
  const query = "?stageId=" + encodeURIComponent(stageId);
  const load = useCallback(async () => {
    const [avancements,livrables,observations,reunions] = await Promise.all([
      list("/api/avancements"+query), list("/api/livrables"+query), list("/api/observations"+query),
      list("/api/reunions")
    ]);
    return {avancements,livrables,observations,reunions};
  },[query,revision]);
  const screen = useScreen(load);
  const a = useForm({description:"",dateDeclaration:"",statut:"EN_ATTENTE"});
  const l = useForm({titre:"",description:"",lien:"",dateDepot:""});
  const {avancements,livrables,observations,reunions} = screen.data ?? {avancements:[],livrables:[],observations:[],reunions:[]};
  const respond = (r,reponse) => screen.mutate(
    ()=>Api.patch("/api/reunions/"+r.id+"/reponse",{reponse,dateHeure:r.dateHeure}),
    reponse==="ACCEPTEE" ? "Réunion acceptée." : "Réunion refusée."
  );
  const submitA = () => screen.mutate(()=>Api.post("/api/avancements",{stageId,...a.form}),
    "Avancement déclaré.",()=>a.setForm(previous=>({...previous,description:"",dateDeclaration:""})));
  const submitL = () => screen.mutate(()=>Api.post("/api/livrables",{stageId,...l.form}),"Livrable déposé.",l.reset);
  return <>
    <Feedback message={screen.message}/>
    <div className="panel">
      <h2>Invitations aux réunions</h2>
      <p className="muted">Répondez aux propositions de vos encadrants. Une réponse est définitive pour le créneau proposé.</p>
      <div className="actions">
        <Button id="btn-refresh-invitations" variant="btn-secondary" disabled={screen.loading||screen.busy}
          onClick={()=>setRevision(v=>v+1)}>Actualiser les invitations</Button>
      </div>
      <Table id="reunions-etudiant-body" headers={["Date et heure","Stage","Compte-rendu","Votre réponse","Actions"]} items={reunions} screen={screen}
        cells={r=>[reunionDate(r.dateHeure),r.sujetStage ?? "#"+r.stageId,r.compteRendu,reunionStatusLabel(r.reponseEtudiant),
          r.reponseEtudiant==="EN_ATTENTE"?[
            <Button key="accept" disabled={screen.disabled} onClick={()=>respond(r,"ACCEPTEE")}>Accepter</Button>,
            <Button key="refuse" variant="btn-danger" disabled={screen.disabled} onClick={()=>respond(r,"REFUSEE")}>Refuser</Button>
          ]:""]}/>
    </div>
    <div className="panel form-grid">
      <h2>Déclarer un avancement</h2>
      <Field label="Description" id="a-desc" type="textarea" {...a.bind("description")}/>
      <Field label="Date" id="a-date" type="date" {...a.bind("dateDeclaration")}/>
      <Select label="Statut" id="a-statut" items={["EN_ATTENTE","EN_COURS"]} placeholder={false} {...a.bind("statut")}/>
      <Button id="btn-avancement" onClick={submitA} disabled={screen.disabled}>Enregistrer</Button>
    </div>
    <div className="panel form-grid">
      <h2>Déposer un livrable</h2>
      <Field label="Titre" id="l-titre" {...l.bind("titre")}/>
      <Field label="Description" id="l-desc" type="textarea" {...l.bind("description")}/>
      <Field label="Lien" id="l-lien" placeholder="https://..." {...l.bind("lien")}/>
      <Field label="Date" id="l-date" type="date" {...l.bind("dateDepot")}/>
      <Button id="btn-livrable" onClick={submitL} disabled={screen.disabled}>Déposer</Button>
    </div>
    <div>
      <h2>Avancements</h2>
      <Table id="avancements-body" headers={["Date","Description","Statut"]} items={avancements} screen={screen}
        cells={a=>[a.dateDeclaration,a.description,a.statut]}/>
      <h2 style={{marginTop:"1rem"}}>Livrables</h2>
      <Table id="livrables-body" headers={["Titre","Lien","Date","Statut"]} items={livrables} screen={screen}
        cells={l=>[l.titre,<Link value={l.lien}/>,l.dateDepot,l.statut]}/>
      <h2 style={{marginTop:"1rem"}}>Observations de l'encadrant</h2>
      <Table id="observations-body" headers={["Date","Contenu"]} items={observations} screen={screen}
        cells={o=>[o.dateObservation,o.contenu]}/>
    </div>
  </>;
}
