package repro;

import java.util.List;

import javax.persistence.*;

/** Support model: the same {@code @ElementCollection}, without the {@code @Embedded} indirection. */
public interface DirectElementCollection {

    @Entity(name = "DirectElementCollectionEmployee")
    @Table(name = "EMPLOYEE")
    class Employee {
        @Id
        @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "DirectElementCollection.EMPLOYEE_SEQ")
        @SequenceGenerator(name = "DirectElementCollection.EMPLOYEE_SEQ", sequenceName = "EMPLOYEE_SEQ", allocationSize = 1)
        @Column(name = "EMPLOYEE_PK")
        Integer id;
        String name;
        @ElementCollection
        @CollectionTable(name = "PHONE", joinColumns = @JoinColumn(name = "EMPLOYEE_FK"))
        List<Phone> phones;
    }

    @Embeddable
    class Phone {
        String number;
    }
}
