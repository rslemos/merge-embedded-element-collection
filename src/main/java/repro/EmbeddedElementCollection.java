package repro;

import java.util.List;

import jakarta.persistence.*;

/**
 * The failing model: the {@code @ElementCollection} lives inside an {@code @Embedded} object.
 * <p>
 * (An interface only to group the classes: its nested classes are implicitly public static.)
 */
public interface EmbeddedElementCollection {

    @Entity(name = "EmbeddedElementCollectionEmployee")
    @Table(name = "EMPLOYEE")
    class Employee {
        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "EmbeddedElementCollection.EMPLOYEE_SEQ")
        @SequenceGenerator(name = "EmbeddedElementCollection.EMPLOYEE_SEQ", sequenceName = "EMPLOYEE_SEQ", allocationSize = 1)
        @Column(name = "EMPLOYEE_PK")
        Integer id;
        String name;
        @Embedded PhoneList phoneList = new PhoneList();

        public void setId(Integer id) { this.id = id; }
        public void setName(String name) { this.name = name; }

        /** The JSON has no indirection level. */
        public void setPhones(List<Phone> phones) { phoneList.phones = phones; }
    }

    @Embeddable
    class PhoneList {
        @ElementCollection
        @CollectionTable(name = "PHONE", joinColumns = @JoinColumn(name = "EMPLOYEE_FK"))
        List<Phone> phones;
    }

    @Embeddable
    class Phone {
        String number;

        public void setNumber(String number) { this.number = number; }
    }
}
