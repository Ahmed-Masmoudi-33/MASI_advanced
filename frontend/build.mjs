import { build } from "esbuild";
import { mkdir, copyFile } from "node:fs/promises";
import { fileURLToPath } from "node:url";
import path from "node:path";

const root = path.dirname(fileURLToPath(import.meta.url));
const outfile = path.join(root, "dist", "react-app.js");
await mkdir(path.dirname(outfile), { recursive: true });
await build({
  absWorkingDir: root,
  entryPoints: ["src/main.jsx"],
  outfile,
  bundle: true,
  minify: true,
  jsx: "automatic",
  define: { "process.env.NODE_ENV": '"production"' },
  target: ["es2020"],
  format: "iife",
  legalComments: "eof",
  logLevel: "info"
});
if (process.argv.includes("--local")) {
  const dest = path.resolve(root, "../src/main/resources/static/js/react-app.js");
  await mkdir(path.dirname(dest), { recursive: true });
  await copyFile(outfile, dest);
  console.log("Bundle React intégré aux ressources Spring Boot.");
}
