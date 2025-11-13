package com.tcmq.ruleservice.dto;

import java.io.Serializable;

public class TradeMessage implements Serializable {
    public String tradeId;
    public double quantity;
    public double price;

    public TradeMessage() {}

    public TradeMessage(String tradeId, double quantity, double price) {
        this.tradeId = tradeId;
        this.quantity = quantity;
        this.price = price;
    }

    public String getTradeId() { return tradeId; }
    public void setTradeId(String tradeId) { this.tradeId = tradeId; }
    public double getQuantity() { return quantity; }
    public void setQuantity(double quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
