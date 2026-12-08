-- first trigger

CREATE FUNCTION register_student()
RETURNS TRIGGER AS $$
DECLARE 
    missing_prerequisites INT;
    course_capacity INT;
    registered_count INT;
    next_pos INT;
BEGIN

    IF EXISTS (
        SELECT 1 FROM Registrations
        WHERE student = NEW.student AND course = NEW.course
    ) THEN
        RAISE EXCEPTION 'Student % is already registered or waiting for course %', NEW.student, NEW.course;
    END IF;



    IF EXISTS (
        SELECT 1 FROM PassedCourses
        WHERE student = NEW.student AND course = NEW.course
    ) THEN
        RAISE EXCEPTION 'Student % has already passed course %', NEW.student, NEW.course;
    END IF;



    SELECT COUNT(*) INTO missing_prerequisites
    FROM Prerequisites
    WHERE course = NEW.course
    AND prerequisite NOT IN (
        SELECT course
        FROM PassedCourses
        WHERE student = NEW.student
    );
    
    IF missing_prerequisites > 0 THEN
        RAISE EXCEPTION 'Student % is missing prerequisites for course %', NEW.student, NEW.course;
    END IF;



    SELECT capacity INTO course_capacity
    FROM LimitedCourses
    WHERE code = NEW.course;
    
    SELECT COUNT(*) INTO registered_count
    FROM Registered
    WHERE course = NEW.course;
    
    IF course_capacity IS NOT NULL AND registered_count >= course_capacity THEN
        SELECT COALESCE(MAX(position), 0) + 1 INTO next_pos
        FROM WaitingList
        WHERE course = NEW.course;

        INSERT INTO WaitingList(student, course, position)
        VALUES(NEW.student, NEW.course, next_pos);
    ELSE
        INSERT INTO Registered(student, course)
        VALUES(NEW.student, NEW.course);
    END IF;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER student_registration
INSTEAD OF INSERT ON Registrations
FOR EACH ROW
EXECUTE FUNCTION register_student();



-- second trigger

CREATE FUNCTION unregister_student()
RETURNS TRIGGER AS $$
DECLARE
    removed_pos INT;
    first_waiting_student TEXT;
BEGIN
    IF OLD.status = 'waiting' THEN
        SELECT position INTO removed_pos
        FROM WaitingList
        WHERE OLD.student = student AND OLD.course = course;

        DELETE FROM WaitingList
        WHERE OLD.student = student AND OLD.course = course;

        UPDATE WaitingList
        SET position = position - 1
        WHERE course = OLD.course AND position > removed_pos;

    ELSE

        DELETE FROM Registered
        WHERE OLD.student = student AND OLD.course = course;
        
        IF NOT EXISTS (
            SELECT 1
            FROM LimitedCourses
            WHERE LimitedCourses.code = OLD.course
              AND LimitedCourses.capacity <= (
                  SELECT COUNT(*)
                  FROM Registered
                  WHERE Registered.course = OLD.course
              )
        ) THEN
        
            SELECT student INTO first_waiting_student
            FROM WaitingList
            WHERE course = OLD.course
            AND position = 1;

            IF first_waiting_student IS NOT NULL THEN
                INSERT INTO Registered(student, course)
                VALUES (first_waiting_student, OLD.course);

                DELETE FROM WaitingList
                WHERE student = first_waiting_student AND course = OLD.course;

                UPDATE WaitingList
                SET position = position - 1
                WHERE course = OLD.course;
            END IF;
        END IF;
    END IF;

    RETURN OLD;
END;
$$ LANGUAGE plpgsql;



CREATE TRIGGER student_unregistration
INSTEAD OF DELETE ON Registrations
FOR EACH ROW
EXECUTE FUNCTION unregister_student();