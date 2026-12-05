//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.5 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source. 
//


package com.fooddelivery.soap.generated;

import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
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
 *         <element name="orderId" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="restaurantId" type="{http://www.w3.org/2001/XMLSchema}string"/>
 *         <element name="item" type="{http://fooddelivery.com/pos}OrderItem" maxOccurs="unbounded"/>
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
    "orderId",
    "restaurantId",
    "item"
})
@XmlRootElement(name = "pushOrderToKitchenRequest")
public class PushOrderToKitchenRequest {

    @XmlElement(required = true)
    protected String orderId;
    @XmlElement(required = true)
    protected String restaurantId;
    @XmlElement(required = true)
    protected List<OrderItem> item;

    /**
     * Obtient la valeur de la propriété orderId.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getOrderId() {
        return orderId;
    }

    /**
     * Définit la valeur de la propriété orderId.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setOrderId(String value) {
        this.orderId = value;
    }

    /**
     * Obtient la valeur de la propriété restaurantId.
     * 
     * @return
     *     possible object is
     *     {@link String }
     *     
     */
    public String getRestaurantId() {
        return restaurantId;
    }

    /**
     * Définit la valeur de la propriété restaurantId.
     * 
     * @param value
     *     allowed object is
     *     {@link String }
     *     
     */
    public void setRestaurantId(String value) {
        this.restaurantId = value;
    }

    /**
     * Gets the value of the item property.
     * 
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the item property.</p>
     * 
     * <p>
     * For example, to add a new item, do as follows:
     * </p>
     * <pre>
     * getItem().add(newItem);
     * </pre>
     * 
     * 
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link OrderItem }
     * </p>
     * 
     * 
     * @return
     *     The value of the item property.
     */
    public List<OrderItem> getItem() {
        if (item == null) {
            item = new ArrayList<>();
        }
        return this.item;
    }

}
