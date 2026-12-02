-- first trigger

CREATE FUNCTION register_student()
RETURNS TRIGGER AS $$
DECLARE 
    already_registered INT;
    already_waiting INT;
    missing_prerequisites INT;
    course_capacity INT;
    registered_count INT;
BEGIN 
    SELECT COUNT(*) INTO already_registered
    FROM Registered
    WHERE student = NEW.student AND course = NEW.course;
    
    IF already_registered > 0 THEN
        RAISE EXCEPTION 'Student % is already registered for course %', 
                        NEW.student, NEW.course;
    END IF;

    SELECT COUNT(*) INTO already_waiting
    FROM WaitingList
    WHERE student = NEW.student AND course = NEW.course;
    
    IF already_waiting > 0 THEN
        RAISE EXCEPTION 'Student % is already waiting for course %', 
                        NEW.student, NEW.course;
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
        RAISE EXCEPTION 'Student % is missing prerequisites for course %', 
                        NEW.student, NEW.course;
    END IF;
    SELECT capacity INTO course_capacity
    FROM LimitedCourses
    WHERE code = NEW.course;
    
    SELECT COUNT(*) INTO registered_count
    FROM Registered
    WHERE course = NEW.course;
    
    
    IF course_capacity IS NOT NULL AND registered_count >= course_capacity THEN
     
        INSERT INTO WaitingList(student, course, position)
        VALUES(NEW.student, NEW.course, registered_count - course_capacity + 1);
    ELSE
        
        INSERT INTO Registered(student, course)
        VALUES(NEW.student, NEW.course);
    END IF;
    
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER student_registration
INSTEAD OF INSERT ON Registrations
FOR EACH ROW
EXECUTE FUNCTION register_student();

CREATE FUNCTION compact()
RETURNS TRIGGER AS $$
BEGIN
     UPDATE WaitingList
     SET position = position - 1
     WHERE course = OLD.course 
     AND   position > OLD.position;
    RETURN OLD;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER compact_waiting_list
AFTER DELETE ON WaitingList
FOR EACH ROW
EXECUTE FUNCTION compact();
