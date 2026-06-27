package ourfirstbankuganda;

public class Customer {

    private String firstName;
    private String lastName;
    private String nin;
    private String email;
    private String phone;
    private String pin;
    private String dateOfBirth;

    public Customer(String firstName, String lastName, String nin,
                    String email, String phone, String pin, String dateOfBirth) {
        this.firstName   = firstName;
        this.lastName    = lastName;
        this.nin         = nin;
        this.email       = email;
        this.phone       = phone;
        this.pin         = pin;
        this.dateOfBirth = dateOfBirth;
    }

    public String getFirstName()   { return firstName; }
    public String getLastName()    { return lastName; }
    public String getNin()         { return nin; }
    public String getEmail()       { return email; }
    public String getPhone()       { return phone; }
    public String getPin()         { return pin; }
    public String getDateOfBirth() { return dateOfBirth; }
}
