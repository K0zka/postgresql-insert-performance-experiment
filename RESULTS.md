| schema                                                                                                        | table size  | PK index size | other index size | time taken (ms) |
|---------------------------------------------------------------------------------------------------------------|-------------|---------------|------------------|-----------------|
| [schema.sql](src/main/resources/schema.sql)                                                                   | 14628511744 | 3797458944    | 2444804096       | 11890448        |
| [schema-without-column-indexes.sql](src/main/resources/schema-without-column-indexes.sql)                     | 14529822720 | 3834380288    | 0                | 10681573        |
| [schema-pgspecial.sql](src/main/resources/schema-pgspecial.sql)                                               | 7668703232  | 2096742400    | 2408955904       | 10358334        |
| [schema-pgspecial-without-column-indexes.sql](src/main/resources/schema-pgspecial-without-column-indexes.sql) | 7604740096  | 2024177664    | 0                | 8798665         |
| [schema-compression.sql](src/main/resources/schema-compression.sql)                                           | 7605895168  |               |                  | 8783457         |
