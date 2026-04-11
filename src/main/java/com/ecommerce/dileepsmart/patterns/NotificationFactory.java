package com.ecommerce.dileepsmart.patterns;

import com.ecommerce.dileepsmart.enums.EventType;



public class NotificationFactory {

    public static String create(EventType eventType) {
        String msg;
        switch (eventType) {
            case ORDER_PLACED:
                msg="Your Order has been placed Successfully";
                break;
            case ORDER_SHIPPED:
                msg="Your Order has been shipped";
                break;
            case STOCK_LOW:
                msg="Stock is low";
                break;
            case USER_REGISTERED:
                msg="User is registered successfully";
                break;
            default:
                msg="Exception in event type";
                break;
        }
        return msg;
    }

}
