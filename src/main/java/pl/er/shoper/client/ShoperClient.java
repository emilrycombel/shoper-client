package pl.er.shoper.client;

import pl.er.shoper.client.competition.CompetitionClient;
import pl.er.shoper.client.message.MessageClient;
import pl.er.shoper.client.offer.OfferClient;
import pl.er.shoper.client.order.OrderClient;
import pl.er.shoper.client.product.ProductClient;

public class ShoperClient {

    private final ProductClient products;
    private final OfferClient offers;
    private final OrderClient orders;
    private final MessageClient messages;
    private final CompetitionClient competition;

    public ShoperClient(ProductClient products, OfferClient offers, OrderClient orders,
                        MessageClient messages, CompetitionClient competition) {
        this.products = products;
        this.offers = offers;
        this.orders = orders;
        this.messages = messages;
        this.competition = competition;
    }

    public ProductClient products() {
        return products;
    }

    public OfferClient offers() {
        return offers;
    }

    public OrderClient orders() {
        return orders;
    }

    public MessageClient messages() {
        return messages;
    }

    public CompetitionClient competition() {
        return competition;
    }
}
