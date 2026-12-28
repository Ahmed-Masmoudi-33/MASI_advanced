import { createRoot } from "react-dom/client";
import { PeoplePage, StagesPage } from "./admin.jsx";
import { ReunionsPage, ObservationsPage, ValidationsPage } from "./teacher.jsx";
import { StudentPage } from "./student.jsx";

const roots = document.querySelectorAll("[data-react-page]");
for (const host of roots) {
  let content;
  switch (host.dataset.reactPage) {
    case "etudiants": case "enseignants": case "entreprises":
      content = <PeoplePage kind={host.dataset.reactPage}/>; break;
    case "stages": content = <StagesPage/>; break;
    case "reunions": content = <ReunionsPage/>; break;
    case "observations": content = <ObservationsPage/>; break;
    case "validations": content = <ValidationsPage/>; break;
    case "etudiant": {
      const stageId = Number(host.dataset.stageId);
      if (Number.isSafeInteger(stageId) && stageId > 0) content = <StudentPage stageId={stageId}/>;
      else content = <p className="muted">Stage indisponible.</p>;
      break;
    }
    default: continue;
  }
  createRoot(host).render(content);
}
