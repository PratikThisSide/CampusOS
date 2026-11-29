const fs = require('fs');

const buf = fs.readFileSync('research/processed/stage6_reanalysis_sobol_ci.json');
let text = buf.toString('utf16le');
if (text.charCodeAt(0) === 0xFEFF) {
  text = text.slice(1);
}
const data = JSON.parse(text);
console.log(JSON.stringify(data, null, 2));
