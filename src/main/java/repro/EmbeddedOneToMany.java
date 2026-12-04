package repro;

import java.util.List;

import jakarta.persistence.*;

/** Support model: the same {@code @Embedded} indirection, with {@code @OneToMany} instead of {@code @ElementCollection}. */
public interface EmbeddedOneToMany {

    @Entity(name = "EmbeddedOneToManyEmployee")
    @Table(name = "EMPLOYEE")
    class Employee {
        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "EmbeddedOneToMany.EMPLOYEE_SEQ")
        @SequenceGenerator(name = "EmbeddedOneToMany.EMPLOYEE_SEQ", sequenceName = "EMPLOYEE_SEQ", allocationSize = 1)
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
        // nullable = false: without it, EclipseLink never inserts the phone of a new employee (a separate problem);
        // orphanRemoval = true: the JSON carries no phone ids, so john's phones are replaced, not matched.
        @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
        @JoinColumn(name = "EMPLOYEE_FK", nullable = false)
        List<Phone> phones;
    }

    @Entity(name = "EmbeddedOneToManyPhone")
    @Table(name = "PHONE")
    class Phone {
        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "EmbeddedOneToMany.PHONE_SEQ")
        @SequenceGenerator(name = "EmbeddedOneToMany.PHONE_SEQ", sequenceName = "PHONE_SEQ", allocationSize = 1)
        @Column(name = "PHONE_ID")
        Integer id;
        String number;

        public void setNumber(String number) { this.number = number; }
    }
}
