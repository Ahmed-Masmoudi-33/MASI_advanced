// Tests de contrat des vues HTML : le rendu Thymeleaf réel est à vérifier via Docker.
import { test } from "node:test";
import assert from "node:assert/strict";
import { readFileSync, readdirSync } from "node:fs";
import { fileURLToPath } from "node:url";
import path from "node:path";

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "../../src/main/resources/templates");
const view = file => readFileSync(path.join(root,file+".html"),"utf8");
const ssr = ["admin/home","admin/statistiques","enseignant/home"];
const csr = {
  "admin/etudiants":"etudiants", "admin/enseignants":"enseignants", "admin/entreprises":"entreprises",
  "admin/stages":"stages", "enseignant/reunions":"reunions", "enseignant/observations":"observations",
  "enseignant/avancements":"validations"
};
test("Layout : paramètre explicite, chargement React réservé aux modes CSR et HYBRID",()=>{
  const layout=view("layout");
  assert.match(layout,/th:fragment="layout\(title, content, renderMode\)"/);
  const scripts=layout.match(/<script[\s\S]*?<\/script>/g);
  assert.equal(scripts.length,1);
  assert.match(scripts[0],/th:if="\$\{renderMode == 'CSR' or renderMode == 'HYBRID'\}"/);
  assert.match(scripts[0],/th:src="@\{\/js\/react-app\.js\}"/);
  assert.match(layout,/th:attr="data-render-mode=\$\{renderMode\}"/);
});
test("Consultation SSR : login, tableaux de bord, statistiques sans point de montage",()=>{
  assert.match(view("login"),/<body data-render-mode="SSR">/);
  assert.doesNotMatch(view("login"),/react-app\.js|data-react-page/);
  for(const name of ssr){
    const html=view(name);
    assert.match(html,/layout\(~\{::title\}, ~\{::section\}, 'SSR'\)/,name);
    assert.doesNotMatch(html,/data-react-page|react-app\.js/,name);
    assert.match(html,/th:text=|th:each=/,name+" doit inclure les données du serveur");
  }
});
test("Gestion CSR : sept vues explicites avec point de montage React",()=>{
  for(const [name,mount] of Object.entries(csr)){
    const html=view(name);
    assert.match(html,/layout\(~\{::title\}, ~\{::section\}, 'CSR'\)/,name);
    assert.ok(html.includes('data-react-page="'+mount+'"'),name);
    assert.doesNotMatch(html,/th:each=|th:text=/,name+" les données métier sont rendues en React");
  }
});
test("Étudiant : hybride avec un stage, SSR seul en l'absence de stage",()=>{
  const html=view("etudiant/home");
  assert.ok(html.includes("layout(~{::title}, ~{::section}, ${stage != null ? 'HYBRID' : 'SSR'})"));
  assert.ok(html.includes('th:if="${stage != null}" data-react-page="etudiant"'));
  assert.match(html,/th:text="\$\{stage\.sujet\}"/);
  assert.match(html,/th:if="\$\{stage == null\}"/);
});
test("Toutes les vues utilisant le layout déclarent un mode",()=>{
  const paths=readdirSync(root,{recursive:true}).filter(x=>typeof x==="string"&&x.endsWith(".html"));
  const layoutViews=paths.map(p=>p.replace(/\\/g,"/").slice(0,-5)).filter(p=>view(p).includes("layout :: layout("));
  assert.equal(layoutViews.length,11);
  for(const name of layoutViews)assert.ok(ssr.includes(name)||Object.hasOwn(csr,name)||name==="etudiant/home",name);
});
