package com.fooddelivery.template;

import com.fooddelivery.entity.Order;
import com.fooddelivery.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class OrderConfirmationTemplateTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void confirmationPageRendersWithoutThymeleafExpressionErrors() throws Exception {
        MockHttpSession session = new MockHttpSession();
        User user = new User();
        user.setId(1L);
        user.setEmail("customer@example.com");
        user.setRole("ROLE_CUSTOMER");
        session.setAttribute("loggedUser", user);

        Order order = new Order();
        order.setId(99L);
        order.setDeliveryLocation("123 Main Street");
        order.setTotalAmount(250.0);
        session.setAttribute("lastOrder", order);
        session.setAttribute("lastOrderNotification", "Order placed successfully.");
        session.setAttribute("lastOrderEmailSent", true);

        mockMvc.perform(get("/order/confirmation").session(session))
                .andExpect(status().isOk())
                .andExpect(view().name("order-confirmation"));
    }
}
