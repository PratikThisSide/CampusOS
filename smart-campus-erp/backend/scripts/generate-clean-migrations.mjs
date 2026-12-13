import { readdir, readFile, mkdir, writeFile } from 'node:fs/promises'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const scriptDir = path.dirname(fileURLToPath(import.meta.url))
const backendDir = path.resolve(scriptDir, '..')
const sourceDir = path.join(backendDir, 'src/main/resources/db/migration')
const outputDir = path.join(backendDir, 'src/main/resources/db/migration-clean')
const checkOnly = process.argv.includes('--check')

function splitStatements(sql) {
  const statements = []
  let start = 0
  let singleQuoted = false
  let doubleQuoted = false
  let lineComment = false
  let blockCommentDepth = 0
  let dollarTag = null

  for (let i = 0; i < sql.length; i += 1) {
    const char = sql[i]
    const next = sql[i + 1]

    if (lineComment) {
      if (char === '\n') lineComment = false
      continue
    }
    if (blockCommentDepth > 0) {
      if (char === '/' && next === '*') { blockCommentDepth += 1; i += 1 }
      else if (char === '*' && next === '/') { blockCommentDepth -= 1; i += 1 }
      continue
    }
    if (dollarTag) {
      if (sql.startsWith(dollarTag, i)) {
        i += dollarTag.length - 1
        dollarTag = null
      }
      continue
    }
    if (singleQuoted) {
      if (char === '\\') { i += 1; continue }
      if (char === "'" && next === "'") { i += 1; continue }
      if (char === "'") singleQuoted = false
      continue
    }
    if (doubleQuoted) {
      if (char === '"' && next === '"') { i += 1; continue }
      if (char === '"') doubleQuoted = false
      continue
    }

    if (char === '-' && next === '-') { lineComment = true; i += 1; continue }
    if (char === '/' && next === '*') { blockCommentDepth = 1; i += 1; continue }
    if (char === "'") { singleQuoted = true; continue }
    if (char === '"') { doubleQuoted = true; continue }
    if (char === '$') {
      const match = sql.slice(i).match(/^\$[A-Za-z_][A-Za-z0-9_]*\$|^\$\$/)
      if (match) { dollarTag = match[0]; i += dollarTag.length - 1; continue }
    }
    if (char === ';') {
      statements.push(sql.slice(start, i + 1))
      start = i + 1
    }
  }

  if (start < sql.length) statements.push(sql.slice(start))
  return statements
}

function removeComments(sql) {
  return sql
    .replace(/\/\*[\s\S]*?\*\//g, ' ')
    .replace(/--[^\r\n]*/g, ' ')
}

function normalizeNewlines(text) {
  return text.replace(/\r\n?/g, '\n')
}

function firstKeyword(statement) {
  const stripped = removeComments(statement).trimStart()
  return stripped.match(/^[A-Za-z]+/)?.[0]?.toUpperCase() ?? ''
}

function containsMutation(statement) {
  const stripped = removeComments(statement)
  return /\b(?:INSERT\s+INTO|UPDATE\s+[A-Za-z_][A-Za-z0-9_]*|DELETE\s+FROM|MERGE\s+INTO)\b/i.test(stripped)
}

function cleanMigration(sql, fileName) {
  const statements = splitStatements(normalizeNewlines(sql))
  const retained = []
  let removed = 0

  for (const statement of statements) {
    const keyword = firstKeyword(statement)
    const isSeedMutation = ['INSERT', 'UPDATE', 'DELETE', 'MERGE', 'WITH'].includes(keyword)
      || (keyword === 'DO' && containsMutation(statement))
    if (isSeedMutation) removed += 1
    else retained.push(statement)
  }

  const header = `-- Clean production install derived from db/migration/${fileName}; data mutations omitted.\n`
  return { sql: header + retained.join(''), removed }
}

const sourceFiles = (await readdir(sourceDir))
  .filter(name => /^V\d+__.*\.sql$/.test(name))
  .sort((a, b) => Number(a.match(/^V(\d+)/)[1]) - Number(b.match(/^V(\d+)/)[1]))

if (sourceFiles.length === 0) throw new Error(`No versioned migrations found in ${sourceDir}`)
if (!checkOnly) await mkdir(outputDir, { recursive: true })

let stale = false
for (const fileName of sourceFiles) {
  const source = await readFile(path.join(sourceDir, fileName), 'utf8')
  const result = cleanMigration(source, fileName)
  const outputPath = path.join(outputDir, fileName)

  if (checkOnly) {
    let current
    try { current = await readFile(outputPath, 'utf8') } catch { current = null }
    if (current === null || normalizeNewlines(current) !== result.sql) {
      stale = true
      process.stdout.write(`stale ${fileName}\n`)
    }
  } else {
    await writeFile(outputPath, result.sql, 'utf8')
    process.stdout.write(`${fileName}: removed ${result.removed} data mutations\n`)
  }
}

if (checkOnly && stale) process.exitCode = 1
if (checkOnly && !stale) process.stdout.write(`Clean migrations match ${sourceFiles.length} legacy migration sources.\n`)
