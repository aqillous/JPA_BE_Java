package ABB.Tech.Class2.test.response;

public record CourseResponse (
        Long id,
        String title,
        Integer credit,
        String teacher,
        Integer capacity
) {
}
