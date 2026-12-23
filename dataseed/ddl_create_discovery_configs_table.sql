CREATE TABLE discovery_configs (
   "id" int not null generated always as identity,
   "discovery_id" int,
   "type" text not null,
   "code" text not null,
   "min" int null,
   "max" int null,
   "label" text null,
   "rating" smallint null,
   "sort_order" smallint null,
   "description" text null,
   "editable" text null DEFAULT 'NONE',
   PRIMARY KEY ("id")
 );