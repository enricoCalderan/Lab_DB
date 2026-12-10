CREATE OR REPLACE VIEW studentData AS
SELECT idnr, jsonb_build_object(
  'student', idnr,
  'name', name,
  'finished', COALESCE ((SELECT jsonb_agg(jsonb_build_object(
                'course',course,
                'grade', grade))
               FROM FinishedCourses -- You'll likely need more stuff here
               WHERE student = B.idnr)
              -- jsonb_agg has the quirk that it produces null instead of [] for empty results,
              --   so we coalesce the whole function result to an empty JSON array
              , jsonb_build_array())
  ) AS jsonData
  FROM BasicInformation B; -- You'll probably want a join here