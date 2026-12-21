const fs = require('fs');
const lines = fs.readFileSync('paper.txt', 'utf8').split('\n');

const blocks = [];
let inTable = false;
let tableTitle = '';
let tableData = [];

for (const line of lines) {
    if (line.trim() === '') continue;

    if (line.startsWith('[IMAGE: ')) {
        const imgName = line.replace('[IMAGE: visuals/', '').replace('.svg]', '').trim();
        blocks.push({ type: 'custom_figure', path: 'visuals/' + imgName + '.svg' });
        continue;
    }

    if (line.startsWith('[TABLE_START: ')) {
        inTable = true;
        tableTitle = line.replace('[TABLE_START: ', '').replace(']', '').trim();
        tableData = [];
        continue;
    }

    if (line === '[TABLE_END]') {
        inTable = false;
        if (tableData.length > 0) {
            const headers = tableData[0].split('|').map(s => s.trim()).filter(s => s);
            const rows = [];
            for (let i = 2; i < tableData.length; i++) { 
                const row = tableData[i].split('|').map(s => s.trim()).filter(s => s);
                if (row.length > 0) rows.push(row);
            }
            blocks.push({
                type: 'custom_table',
                caption: tableTitle,
                headers: headers,
                rows: rows
            });
        }
        continue;
    }

    if (inTable) {
        tableData.push(line);
        continue;
    }

    if (line.startsWith('# ')) {
        blocks.push({ type: 'heading_1', text: line.substring(2).trim() });
        continue;
    }

    if (line.startsWith('## ')) {
        blocks.push({ type: 'heading_2', text: line.substring(3).trim() });
        continue;
    }

    blocks.push({ type: 'paragraph', text: line.trim() });
}

fs.writeFileSync('manuscript_model.json', JSON.stringify({ blocks: blocks }, null, 2));
console.log('Built manuscript_model.json');
