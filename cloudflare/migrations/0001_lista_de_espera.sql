CREATE TABLE lista_de_espera (
  email TEXT PRIMARY KEY,
  criado_em TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%SZ', 'now'))
) WITHOUT ROWID;
