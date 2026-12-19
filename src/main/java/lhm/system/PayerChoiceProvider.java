package lhm.system;

import lhm.model.Client;

/** Stands for the client's screen: asked by PaymentSystem for the payer type. */
@FunctionalInterface
public interface PayerChoiceProvider {
    PayerChoice requestPayerType(Client client);
}
