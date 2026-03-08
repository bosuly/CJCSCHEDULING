package schedulingsys;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Schedule {
    private final IntegerProperty id;
    private final StringProperty teacherName;
    private final StringProperty department;
    private final StringProperty course;
    private final StringProperty subject;
    private final StringProperty roomName;
    private final StringProperty day;
    private final StringProperty timeRange;
    private final StringProperty timestamp;

    public Schedule(int id, String teacherName, String department, String course, String subject, String roomName, String day, String timeRange, String timestamp) {
        this.id = new SimpleIntegerProperty(id);
        this.teacherName = new SimpleStringProperty(teacherName);
        this.department = new SimpleStringProperty(department);
        this.course = new SimpleStringProperty(course);
        this.subject = new SimpleStringProperty(subject);
        this.roomName = new SimpleStringProperty(roomName);
        this.day = new SimpleStringProperty(day);
        this.timeRange = new SimpleStringProperty(timeRange);
        this.timestamp = new SimpleStringProperty(timestamp);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getTeacherName() { return teacherName.get(); }
    public StringProperty teacherNameProperty() { return teacherName; }

    public String getDepartment() { return department.get(); }
    public StringProperty departmentProperty() { return department; }

    public String getCourse() { return course.get(); }
    public StringProperty courseProperty() { return course; }

    public String getSubject() { return subject.get(); }
    public StringProperty subjectProperty() { return subject; }

    public String getRoomName() { return roomName.get(); }
    public StringProperty roomNameProperty() { return roomName; }

    public String getDay() { return day.get(); }
    public StringProperty dayProperty() { return day; }

    public String getTimeRange() { return timeRange.get(); }
    public StringProperty timeRangeProperty() { return timeRange; }

    public String getTimestamp() { return timestamp.get(); }
    public StringProperty timestampProperty() { return timestamp; }
}
