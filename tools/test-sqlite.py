#!/usr/bin/env python3
"""Checks actual SQL from Database.kt in desktop SQLite; Android Room test is separate."""
import re, sqlite3, pathlib
root=pathlib.Path(__file__).resolve().parents[1]
s=(root/'app/src/main/java/es/comanda/app/data/Database.kt').read_text()
db=sqlite3.connect(':memory:');db.execute('PRAGMA foreign_keys=ON')
db.executescript('CREATE TABLE orders (id TEXT NOT NULL PRIMARY KEY,payload TEXT NOT NULL); CREATE TABLE products (id TEXT NOT NULL PRIMARY KEY,payload TEXT NOT NULL); CREATE TABLE meta (id TEXT NOT NULL PRIMARY KEY,value TEXT NOT NULL);')
db.execute('INSERT INTO orders VALUES (?,?)',('legacy','{}'));db.execute('INSERT INTO products VALUES (?,?)',('custom','{"price":420}'));db.execute('INSERT INTO meta VALUES (?,?)',('seeded','1'))
columns=re.search(r'val columns=listOf\((.*?)\)',s).group(1)
for col in re.findall(r'"([^"]+)"',columns): db.execute('ALTER TABLE orders ADD COLUMN '+col)
for sql in re.findall(r'db\.execSQL\("(CREATE (?:TABLE|INDEX) IF NOT EXISTS [^"$]+)"\)',s):db.execute(sql)
indices=re.search(r'listOf\(("active,updated,id".*?)\)\.forEach',s).group(1)
for cols in re.findall(r'"([^"]+)"',indices):db.execute('CREATE INDEX IF NOT EXISTS index_orders_'+cols.replace(',','_')+' ON orders ('+cols+')')
assert db.execute('SELECT payload FROM products WHERE id="custom"').fetchone()==('{"price":420}',)
assert db.execute('SELECT value FROM meta WHERE id="seeded"').fetchone()==('1',)
assert db.execute('SELECT payload FROM orders WHERE id="legacy"').fetchone()==('{}',)
print('OK · migración DDL preserva filas y metadatos')
def query(prefix):return next(sql for sql in re.findall(r'@Query\("([^"]+)"\)',s) if sql.startswith(prefix))
for i in range(65):
    db.execute('INSERT INTO orders(id,payload,active,status,tableName,zone,created,updated,pending,searchText,archivedAt) VALUES (?,?,?,?,?,?,?,?,?,?,?)',(f'a{i:02}','{}',0,'Archivada','18','Arriba',100,100+i,0,'mesa 18 cafe',100))
    db.execute('INSERT INTO order_usage VALUES (?,?,?)',(f'a{i:02}','coffee',2))
for id,active,status,pending,archivedAt in [('pending',0,'Archivada',1,100),('new',0,'Archivada',0,300),('trash',0,'Papelera',0,100),('active',1,'Registrada',0,None)]:
    db.execute('INSERT INTO orders(id,payload,active,status,tableName,zone,created,updated,pending,searchText,archivedAt) VALUES (?,?,?,?,?,?,?,?,?,?,?)',(id,'{}',active,status,'5','Abajo',200,500,pending,'mesa 5',archivedAt))
active=db.execute(query('SELECT * FROM orders WHERE active=1')).fetchall();assert {r[0] for r in active}=={'legacy','active'}
print('OK · arranque solo consulta activas')
history=query('SELECT * FROM orders WHERE active=0')
params=dict(status='Archivada',zone='Arriba',from_=0,until=999,query='cafe',limit=30,offset=0);params['from']=params.pop('from_')
pages=[]
for offset in (0,30,60):
    params['offset']=offset;pages.append(db.execute(history,params).fetchall())
assert list(map(len,pages))==[30,30,5] and len({r[0] for p in pages for r in p})==65
params.update(query='',offset=0);assert len(db.execute(history,params).fetchall())==30
params.update(query='NO-EXISTE');assert not db.execute(history,params).fetchall()
print('OK · paginación 30/30/5, filtros y búsqueda vacía')
assert db.execute('SELECT SUM(quantity) FROM order_usage').fetchone()==(130,)
assert db.execute(query('DELETE FROM orders WHERE active=0'),dict(cutoff=100)).rowcount==65
assert {r[0] for r in db.execute('SELECT id FROM orders')}=={'legacy','pending','new','trash','active'}
assert db.execute('SELECT count(*) FROM order_usage').fetchone()==(0,)
print('OK · caducidad protege pendientes, activas, recientes y papelera; cascada de frecuencias')
assert len(db.execute('PRAGMA index_list(orders)').fetchall())==7
print('OK · seis índices explícitos de órdenes más clave primaria')
print('5/5 comprobaciones SQLite aprobadas (no sustituye la validación Room en Android).')
