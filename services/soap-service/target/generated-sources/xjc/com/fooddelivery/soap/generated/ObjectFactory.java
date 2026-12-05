//
// Ce fichier a été généré par Eclipse Implementation of JAXB, v4.0.5 
// Voir https://eclipse-ee4j.github.io/jaxb-ri 
// Toute modification apportée à ce fichier sera perdue lors de la recompilation du schéma source. 
//


package com.fooddelivery.soap.generated;

import jakarta.xml.bind.annotation.XmlRegistry;


/**
 * This object contains factory methods for each 
 * Java content interface and Java element interface 
 * generated in the com.fooddelivery.soap.generated package. 
 * <p>An ObjectFactory allows you to programmatically 
 * construct new instances of the Java representation 
 * for XML content. The Java representation of XML 
 * content can consist of schema derived interfaces 
 * and classes representing the binding of schema 
 * type definitions, element declarations and model 
 * groups.  Factory methods for each of these are 
 * provided in this class.
 * 
 */
@XmlRegistry
public class ObjectFactory {


    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes for package: com.fooddelivery.soap.generated
     * 
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link GetMenuRequest }
     * 
     * @return
     *     the new instance of {@link GetMenuRequest }
     */
    public GetMenuRequest createGetMenuRequest() {
        return new GetMenuRequest();
    }

    /**
     * Create an instance of {@link GetMenuResponse }
     * 
     * @return
     *     the new instance of {@link GetMenuResponse }
     */
    public GetMenuResponse createGetMenuResponse() {
        return new GetMenuResponse();
    }

    /**
     * Create an instance of {@link Restaurant }
     * 
     * @return
     *     the new instance of {@link Restaurant }
     */
    public Restaurant createRestaurant() {
        return new Restaurant();
    }

    /**
     * Create an instance of {@link MenuItem }
     * 
     * @return
     *     the new instance of {@link MenuItem }
     */
    public MenuItem createMenuItem() {
        return new MenuItem();
    }

    /**
     * Create an instance of {@link CheckStockRequest }
     * 
     * @return
     *     the new instance of {@link CheckStockRequest }
     */
    public CheckStockRequest createCheckStockRequest() {
        return new CheckStockRequest();
    }

    /**
     * Create an instance of {@link OrderItem }
     * 
     * @return
     *     the new instance of {@link OrderItem }
     */
    public OrderItem createOrderItem() {
        return new OrderItem();
    }

    /**
     * Create an instance of {@link CheckStockResponse }
     * 
     * @return
     *     the new instance of {@link CheckStockResponse }
     */
    public CheckStockResponse createCheckStockResponse() {
        return new CheckStockResponse();
    }

    /**
     * Create an instance of {@link PushOrderToKitchenRequest }
     * 
     * @return
     *     the new instance of {@link PushOrderToKitchenRequest }
     */
    public PushOrderToKitchenRequest createPushOrderToKitchenRequest() {
        return new PushOrderToKitchenRequest();
    }

    /**
     * Create an instance of {@link PushOrderToKitchenResponse }
     * 
     * @return
     *     the new instance of {@link PushOrderToKitchenResponse }
     */
    public PushOrderToKitchenResponse createPushOrderToKitchenResponse() {
        return new PushOrderToKitchenResponse();
    }

}
