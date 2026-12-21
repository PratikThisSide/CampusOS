const fs = require('fs');

const content = fs.readFileSync('CAMPUSOS_FINAL_RESEARCH_PAPER_CORRECTED.md', 'utf8');

const badPatterns = [
  { name: 'â', regex: /â/g },
  { name: 'Ã', regex: /Ã/g },
  { name: 'Î', regex: /Î/g },
  { name: 'replacement_char', regex: /\uFFFD/g },
  { name: 'file:///', regex: /file:\/\/\//g },
  { name: 'TODO', regex: /TODO/g },
  { name: 'TBD', regex: /TBD/g },
  { name: 'PLACEHOLDER', regex: /PLACEHOLDER/g },
  { name: 'Lorem', regex: /Lorem/g },
  { name: 'dummy', regex: /dummy/gi }
];

let foundAny = false;
badPatterns.forEach(p => {
  const matches = content.match(p.regex);
  if (matches) {
    foundAny = true;
    console.log(`Found ${matches.length} instances of: ${p.name}`);
    // Show first instance
    const idx = content.search(p.regex);
    console.log(`  Sample context: ${content.slice(Math.max(0, idx - 40), idx + 60)}`);
  } else {
    console.log(`Zero instances of: ${p.name} (PASS)`);
  }
});

if (!foundAny) {
  console.log('ALL QA AUTOMATED STRING CHECKS PASSED PERFECTLY!');
}
