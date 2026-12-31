// Exécute le bundle de production avec ReactDOM réel dans jsdom et une API simulée.
// Les vraies autorisations, la persistance et le rendu Thymeleaf nécessitent une recette Docker.
import { test } from "node:test";
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { fileURLToPath } from "node:url";
import path from "node:path";
import { JSDOM } from "jsdom";

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)),"../../");
const bundle = readFileSync(path.join(root,"frontend/dist/react-app.js"),"utf8");
const template = name => readFileSync(path.join(root,"src/main/resources/templates",name+".html"),"utf8");
const clone = structuredClone;
const students=[{id:1,nom:"Ben Ali",prenom:"Amine",email:"a@test.local"}];
const teachers=[{id:2,nom:"Zayani",prenom:"M",email:"m@test.local"},{id:3,nom:"Karray",prenom:"Leila",email:"l@test.local"}];
const companies=[{id:4,nom:"Entreprise",adresse:"Sfax",telephone:"12345678",email:"e@test.local"}];
const stages=[{id:5,sujet:"Stage initial",description:"Desc",anneeUniversitaire:"2026-2027",dateDebut:"2026-10-01",dateFin:"2027-01-01",statut:"EN_COURS",etudiant:students[0],enseignant:teachers[0],entreprise:companies[0]}];
const seed={etudiants:students,enseignants:teachers,entreprises:companies,stages,
  reunions:[{id:6,stageId:5,dateHeure:"2026-10-03T10:00:00",compteRendu:"Réunion initiale",sujetStage:"Stage initial",reponseEtudiant:"EN_ATTENTE",dateReponseEtudiant:null}],
  observations:[{id:7,stageId:5,dateObservation:"2026-10-04",contenu:"Observation initiale"}],
  avancements:[{id:8,stageId:5,dateDeclaration:"2026-10-05",description:"Avancement initial",statut:"EN_COURS"}],
  livrables:[{id:9,stageId:5,dateDepot:"2026-10-06",titre:"Rapport initial",description:"desc",lien:"https://example.test/rapport",statut:"DEPOSE"}]};
const pause = ms => new Promise(resolve=>setTimeout(resolve,ms));
async function waitFor(fn, description) {
  const end=Date.now()+3000;
  let last;
  while(Date.now()<end) {
    try { if(fn()) return; } catch(e) { last=e; }
    await pause(10);
  }
  throw new Error("Attente échouée : "+description+(last?"; "+last.message:""));
}
async function fixture(t, name, initialFailure=null, sharedDb=null) {
  const section=template(name).match(/<section[\s\S]*?<\/section>/)[0]
    .replace('data-react-page="etudiant"','data-react-page="etudiant" data-stage-id="5"');
  const dom=new JSDOM('<!doctype html><html><head><meta name="_csrf_header" content="X-XSRF-TOKEN"></head><body><main><div id="react-feedback"></div>'+section+'</main></body></html>',
    {url:"http://localhost:8089/"+name,runScripts:"outside-only",pretendToBeVisual:true});
  t.after(()=>dom.window.close());
  const w=dom.window;w.document.cookie="XSRF-TOKEN=test-token; Path=/";
  const db=sharedDb??clone(seed), calls=[];let next=100, fail=initialFailure;
  const response=(status,data)=>({status,ok:status>=200&&status<300,text:async()=>data===undefined?"":JSON.stringify(data)});
  w.fetch=async(raw,opts)=>{
    const url=new URL(raw,w.location.href),[key,id,op]=url.pathname.slice(5).split("/");
    const method=opts.method,body=opts.body?JSON.parse(opts.body):{};
    calls.push({key,id,op,method,body,query:url.search,headers:opts.headers});
    if(fail&&fail.key===key&&fail.method===method){const status=fail.status;fail=null;return response(status,{message:"Erreur simulée"});}
    const items=db[key];assert.ok(items,"Endpoint simulé inconnu "+key);
    assert.equal(opts.credentials,"same-origin");
    if(method==="GET")return response(200,clone(items.filter(row=>!url.searchParams.has("stageId")||row.stageId===Number(url.searchParams.get("stageId")))));
    assert.equal(opts.headers["X-XSRF-TOKEN"],"test-token");
    function dto(id,fields){
      const item={id,...fields};
      if(key==="stages"){item.etudiant=db.etudiants.find(p=>p.id===fields.etudiantId);item.enseignant=db.enseignants.find(p=>p.id===fields.enseignantId);item.entreprise=db.entreprises.find(p=>p.id===fields.entrepriseId);}
      if(key==="livrables")item.statut="DEPOSE";
      if(key==="reunions"){item.reponseEtudiant="EN_ATTENTE";item.dateReponseEtudiant=null;item.sujetStage=db.stages.find(s=>s.id===fields.stageId)?.sujet;}
      return item;
    }
    if(method==="POST"){const item=dto(next++,body);items.push(item);return response(201,clone(item));}
    const i=items.findIndex(x=>x.id===Number(id));if(i<0)return response(404,{message:"Absent"});
    if(method==="PUT"){items[i]=dto(Number(id),body);return response(200,clone(items[i]));}
    if(method==="DELETE"){items.splice(i,1);return response(204);}
    if(method==="PATCH"){
      if(op==="reponse"&&key==="reunions"){
        if(items[i].dateHeure!==body.dateHeure) return response(409,{message:"Créneau obsolète"});
        if(items[i].reponseEtudiant!=="EN_ATTENTE") return response(409,{message:"Déjà répondu"});
        items[i].reponseEtudiant=body.reponse;items[i].dateReponseEtudiant="2027-01-04T12:15:00";
      }
      else if(op==="enseignant")items[i].enseignant=db.enseignants.find(x=>x.id===body.enseignantId);
      else items[i].statut=key==="avancements"?"TERMINE":"VALIDE";
      return response(200,clone(items[i]));
    }
    throw new Error("Méthode inconnue");
  };
  const errors=[]; w.addEventListener("error",event=>errors.push(event.message));
  w.eval(bundle);
  const get=id=>{const result=w.document.getElementById(id);assert.ok(result,"Élément absent "+id);return result;};
  const has=(id,value)=>waitFor(()=>get(id).textContent.includes(value),id+" contient "+value);
  const lacks=(id,value)=>waitFor(()=>!get(id).textContent.includes(value),id+" ne contient plus "+value);
  const ready=id=>waitFor(()=>!get(id).disabled,id+" actif");
  async function fill(fields){
    for(const [id,value] of Object.entries(fields)){
      const element=get(id);
      const proto=element.tagName==="SELECT"?w.HTMLSelectElement.prototype:element.tagName==="TEXTAREA"?w.HTMLTextAreaElement.prototype:w.HTMLInputElement.prototype;
      Object.getOwnPropertyDescriptor(proto,"value").set.call(element,String(value));
      element.dispatchEvent(new w.Event(element.tagName==="SELECT"?"change":"input",{bubbles:true}));
      await pause(0);
    }
  }
  const click=async id=>{await ready(id);get(id).click();await pause(0);};
  const act=async(id,label,button)=>{
    const row=Array.from(get(id).querySelectorAll("tr")).find(r=>r.textContent.includes(label));assert.ok(row,label);
    const b=Array.from(row.querySelectorAll("button")).find(n=>n.textContent===button);assert.ok(b,button);
    await waitFor(()=>!b.disabled,button+" actif");b.click();await pause(0);
  };
  function verify(){
    assert.deepEqual(errors,[]);
    assert.ok(calls.some(x=>x.method==="GET"));
    assert.equal(w.document.querySelectorAll("[data-react-page]").length,1);
    assert.ok(!bundle.includes("location.reload("));
  }
  return {w,db,calls,get,has,lacks,ready,fill,click,act,verify,failOnce:(key,method,status)=>{fail={key,method,status};}};
}
for(const [kind,original] of [["etudiants","Ben Ali"],["enseignants","Zayani"]])test("React "+kind+" : création, édition, suppression",async t=>{
  const f=await fixture(t,"admin/"+kind);await f.has("table-body",original);
  await f.fill({nom:"Nouveau "+kind,prenom:"Test",email:"new@test.local"});
  await f.click("btn-save");await f.has("table-body","Nouveau "+kind);
  await f.act("table-body","Nouveau "+kind,"Éditer");await f.fill({nom:"Modifié"});
  await f.click("btn-save");await f.has("table-body","Modifié");
  await f.act("table-body","Modifié","Supprimer");await f.lacks("table-body","Modifié");f.verify();
});
test("React entreprises : CRUD, erreur REST et conservation du formulaire",async t=>{
  const f=await fixture(t,"admin/entreprises");await f.has("table-body","Entreprise");
  await f.fill({nom:"Société",adresse:"Tunis",telephone:"12345678",email:"s@test.local"});
  f.failOnce("entreprises","POST",400);await f.click("btn-save");await f.has("msg","Erreur simulée");
  assert.equal(f.get("nom").value,"Société");
  await f.click("btn-save");await f.has("table-body","Société");
  await f.act("table-body","Société","Éditer");await f.fill({nom:"Modifiée"});await f.click("btn-save");await f.has("table-body","Modifiée");
  await f.act("table-body","Modifiée","Supprimer");await f.lacks("table-body","Modifiée");f.verify();
});
test("React stages : sélecteurs, CRUD, affectation",async t=>{
  const f=await fixture(t,"admin/stages");await f.has("table-body","Stage initial");await f.has("etudiantId","Amine Ben Ali");
  await f.fill({sujet:"Nouveau stage",description:"Desc",annee:"2026-2027",debut:"2026-10-01",fin:"2027-01-01",statut:"PLANIFIE",etudiantId:1,enseignantId:2,entrepriseId:4});
  await f.click("btn-save");await f.has("table-body","Nouveau stage");
  await f.act("table-body","Nouveau stage","Éditer");await f.fill({sujet:"Stage modifié"});
  await f.click("btn-save");await f.has("table-body","Stage modifié");
  const id=f.db.stages.find(s=>s.sujet==="Stage modifié").id;
  await f.fill({"aff-stage":id,"aff-enseignant":3});await f.click("btn-affect");await f.has("msg","Affectation effectuée");
  assert.equal(f.db.stages.find(s=>s.id===id).enseignant.id,3);await f.has("table-body","Leila Karray");
  await f.act("table-body","Stage modifié","Supprimer");await f.lacks("table-body","Stage modifié");f.verify();
});
test("React réunions : création, date ISO et suppression",async t=>{
  const f=await fixture(t,"enseignant/reunions");await f.has("reunions-body","Réunion initiale");
  await f.fill({stageId:5,dateHeure:"2026-12-28T12:00",compteRendu:"Nouvelle réunion"});
  await f.click("btn-save");await f.has("reunions-body","Nouvelle réunion");
  assert.equal(f.calls.find(r=>r.method==="POST").body.dateHeure,"2026-12-28T12:00:00");
  await f.act("reunions-body","Nouvelle réunion","Supprimer");await f.lacks("reunions-body","Nouvelle réunion");f.verify();
});
test("React observations : ajout et échappement HTML",async t=>{
  const f=await fixture(t,"enseignant/observations");await f.has("observations-body","Observation initiale");
  await f.fill({stageId:5,dateObservation:"2026-12-28",contenu:"<img src=x onerror=alert(1)>"});
  await f.click("btn-save");await f.has("observations-body","<img src=x onerror=alert(1)>");
  assert.equal(f.get("observations-body").querySelectorAll("img").length,0);f.verify();
});
test("React validations : statuts et retrait des boutons",async t=>{
  const f=await fixture(t,"enseignant/avancements");await f.has("avancements-body","Avancement initial");
  await f.act("avancements-body","Avancement initial","Valider");await f.has("avancements-body","TERMINE");
  await f.act("livrables-body","Rapport initial","Valider");await f.has("livrables-body","VALIDE");
  assert.equal(f.get("livrables-body").querySelectorAll("button").length,0);f.verify();
});
test("React étudiant : deux dépôts et observations filtrées",async t=>{
  const f=await fixture(t,"etudiant/home");await f.has("observations-body","Observation initiale");
  await f.fill({"a-desc":"Nouveau progrès","a-date":"2026-12-28","a-statut":"EN_COURS"});
  await f.click("btn-avancement");await f.has("avancements-body","Nouveau progrès");
  await f.fill({"l-titre":"Nouveau rapport","l-desc":"Desc","l-lien":"https://example.test/new","l-date":"2026-12-28"});
  await f.click("btn-livrable");await f.has("livrables-body","Nouveau rapport");
  assert.ok(f.calls.filter(r=>r.method==="GET"&&r.key!=="reunions").every(r=>r.query==="?stageId=5"));
  assert.ok(f.calls.some(r=>r.method==="GET"&&r.key==="reunions"&&r.query===""));
  assert.ok(f.calls.filter(r=>r.method==="POST").every(r=>r.body.stageId===5));
  assert.equal(f.get("livrables-body").querySelectorAll("a").length,2);f.verify();
});
test("Réunion : invitation, acceptation étudiante et actualisation enseignant",async t=>{
  const db=clone(seed);
  const teacher=await fixture(t,"enseignant/reunions",null,db);
  await teacher.has("reunions-body","En attente de réponse");
  const student=await fixture(t,"etudiant/home",null,db);
  await student.has("reunions-etudiant-body","En attente de réponse");
  await student.act("reunions-etudiant-body","Réunion initiale","Accepter");
  await student.has("reunions-etudiant-body","Acceptée");
  assert.equal(student.get("reunions-etudiant-body").querySelectorAll("button").length,0);
  assert.deepEqual(student.calls.find(r=>r.method==="PATCH").body,{reponse:"ACCEPTEE",dateHeure:"2026-10-03T10:00:00"});
  assert.equal(student.calls.find(r=>r.method==="PATCH").op,"reponse");
  await teacher.click("btn-refresh-reunions");
  await teacher.has("reunions-body","Acceptée");
  await teacher.has("reunions-body","2027-01-04 12:15");
  student.verify();teacher.verify();
});
test("Réunion : refus étudiant, erreur API et confirmation persistante",async t=>{
  const db=clone(seed);
  const student=await fixture(t,"etudiant/home",null,db);
  await student.has("reunions-etudiant-body","En attente de réponse");
  student.failOnce("reunions","PATCH",409);
  await student.act("reunions-etudiant-body","Réunion initiale","Refuser");
  await student.has("msg","Erreur simulée");
  assert.equal(db.reunions[0].reponseEtudiant,"EN_ATTENTE");
  await student.act("reunions-etudiant-body","Réunion initiale","Refuser");
  await student.has("reunions-etudiant-body","Refusée");
  assert.equal(student.get("reunions-etudiant-body").querySelectorAll("button").length,0);
  const teacher=await fixture(t,"enseignant/reunions",null,db);
  await teacher.has("reunions-body","Refusée");
  student.verify();teacher.verify();
});
test("Réponse initiale refusée : message et actions bloquées",async t=>{
  const f=await fixture(t,"admin/etudiants",{key:"etudiants",method:"GET",status:403});
  await f.has("msg","Chargement impossible");assert.equal(f.get("btn-save").disabled,true);f.verify();
});
test("Écriture réussie mais GET échoué : message honnête et actions bloquées",async t=>{
  const f=await fixture(t,"admin/etudiants");await f.has("table-body","Ben Ali");
  await f.fill({nom:"Sauvé",prenom:"S",email:"s@test.local"});
  f.failOnce("etudiants","GET",500);await f.click("btn-save");await f.has("msg","Actualisation impossible");
  assert.ok(f.db.etudiants.some(x=>x.nom==="Sauvé"));assert.equal(f.get("btn-save").disabled,true);f.verify();
});
test("L'étudiant ne disposant d'aucun stage n'a pas de montage React",async t=>{
  const html=template("etudiant/home");
  assert.ok(html.includes('th:if="${stage != null}" data-react-page="etudiant"'));
  const dom=new JSDOM("<body><p>Aucun stage associé pour le moment.</p></body>",{url:"http://localhost:8089",runScripts:"outside-only"});
  t.after(()=>dom.window.close());
  let calls=0;dom.window.fetch=()=>{calls++;throw Error("appel inattendu");};
  dom.window.eval(bundle);await pause(20);assert.equal(calls,0);
});
