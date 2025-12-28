# pg loadgenerator

An experiment to find answers related to insert / update performance in PostgreSQL.

## Questions

 * How much does it help if we reduce unused indexes?
 * How much does it help if we use more postgresql's special data structures? - e.g. bits and enums
 * Would migrating to newer version of PostgreSQL help anything?
 * Could WAL compression help? (by default it is disabled see ```select * from pg_settings where name = 'wal_compression'```)
 * How much could increasing the IO bandwidth help? (This may cost some cash, could we see how much it helps before we spend that money?)

## Some useful queries

To get the storage used by the table:
```sql
select relname,
pg_size_pretty(pg_table_size(relid)),
pg_table_size(relid)
from pg_stat_user_tables;
```

To get the storage used by the indices:
```sql
select indexrelname,
pg_size_pretty(pg_relation_size(indexrelid)),
pg_relation_size(indexrelid)
from pg_stat_user_indexes;
```

## 