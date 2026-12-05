//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.5 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source. 
//


package com.fooddelivery.soap.generated;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;


/**
 * <p>Classe Java pour anonymous complex type.</p>
 * 
 * <p>Le fragment de schéma suivant indique le contenu attendu figurant dans cette classe.</p>
 * 
 * <pre>{@code
 * <complexType>
 *   <complexContent>
 *     <restriction base="{http://www.w3.org/2001/XMLSchema}anyType">
 *       <sequence>
 *         <element name="accepted" type="{http://www.w3.org/2001/XMLSchema}boolean"/>
 *         <element name="estimatedPrepMinutes" type="{http://www.w3.org/2001/XMLSchema}int"/>
 *       </sequence>
 *     </restriction>
 *   </complexContent>
 * </complexType>
 * }</pre>
 * 
 * 
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
    "accepted",
    "estimatedPrepMinutes"
})
@XmlRootElement(name = "pushOrderToKitchenResponse")
public class PushOrderToKitchenResponse {

    protected boolean accepted;
    protected int estimatedPrepMinutes;

    /**
     * Obtient la valeur de la propriété accepted.
     * 
     */
    public boolean isAccepted() {
        return accepted;
    }

    /**
     * Définit la valeur de la propriété accepted.
     * 
     */
    public void setAccepted(boolean value) {
        this.accepted = value;
    }

    /**
     * Obtient la valeur de la propriété estimatedPrepMinutes.
     * 
     */
    public int getEstimatedPrepMinutes() {
        return estimatedPrepMinutes;
    }

    /**
     * Définit la valeur de la propriété estimatedPrepMinutes.
     * 
     */
    public void setEstimatedPrepMinutes(int value) {
        this.estimatedPrepMinutes = value;
    }

}
