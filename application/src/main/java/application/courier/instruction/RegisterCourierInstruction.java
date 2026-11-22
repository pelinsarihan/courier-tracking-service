package application.courier.instruction;

public class RegisterCourierInstruction {

    private final String firstName;
    private final String lastName;

    public RegisterCourierInstruction(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }
}
