package com.omi.ecom.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "payments")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Payment {
//         ✅ All JPA Cascade Types

//    PERSIST
//✔ Parent saved
//✔ Child saved
//❌ Child not deleted
//Meaning: When you save the parent → child also gets saved automatically.


//Meaning: When you update the parent → child also gets updated.
//
//✔ Parent updated
//✔ Child updated

//REMOVE
//Meaning: When you delete the parent → child also gets deleted.
//✔ Parent deleted
//✔ Child deleted

//REFRESH
//Meaning: Reload the parent from the database → child also gets refreshed.
//✔ Reload parent
//✔ Reload child
//Used rarely.

//DETACH
//Meaning: Remove parent from persistence context → child also becomes detached.
//✔ Parent detached
//✔ Child detached
//Not used often.

//ALL
//Meaning: Apply all cascade types (PERSIST + MERGE + REMOVE + REFRESH + DETACH).
//✔ Everything cascades
//Useful when the child depends completely on parent.


        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long paymentId;



        @OneToOne(mappedBy = "payment" ,cascade = {CascadeType.PERSIST,CascadeType.MERGE})
    private  Order order;

    @NotBlank
    @Size(min = 4, message = "Payment method must contain at least 4 characters")
    private String paymentMethod;

    private String pgPaymentId;
    private String pgStatus;
    private String pgResponseMessage;

    private String pgName;

    public Payment(String paymentMethod , String pgPaymentId, String pgStatus, String pgResponseMessage, String pgName) {
        this.paymentMethod=paymentMethod;

        this.pgPaymentId = pgPaymentId;
        this.pgStatus = pgStatus;
        this.pgResponseMessage = pgResponseMessage;
        this.pgName = pgName;
    }
}
