--changeset PradeepMaiya:add_new_column_discoveries
--preconditions onFail:MARK_RAN, onError:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'public' and table_name = 'discoveries' and column_name in ('target_cloud')
ALTER TABLE public.discoveries ADD target_cloud TEXT;