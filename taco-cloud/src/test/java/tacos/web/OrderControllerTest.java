package tacos.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tacos.data.IngredientRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredientRepository ingredientRepository;

    @Test
    void processOrder_shouldRedirect_whenValidInput() throws Exception {
        mockMvc.perform(post("/orders")
                        .param("deliveryName", "John Doe")
                        .param("deliveryStreet", "123 Main St")
                        .param("deliveryCity", "Springfield")
                        .param("deliveryState", "IL")
                        .param("deliveryZip", "62701")
                        .param("ccNumber", "4417123456789113")
                        .param("ccExpiration", "11/26")
                        .param("ccCVV", "123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void processOrder_shouldReturnOrderForm_whenDeliveryNameBlank() throws Exception {
        mockMvc.perform(post("/orders")
                        .param("deliveryName", "")
                        .param("deliveryStreet", "123 Main St")
                        .param("deliveryCity", "Springfield")
                        .param("deliveryState", "IL")
                        .param("deliveryZip", "62701")
                        .param("ccNumber", "4417123456789113")
                        .param("ccExpiration", "11/26")
                        .param("ccCVV", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("orderForm"))
                .andExpect(model().attributeHasFieldErrors("tacoOrder", "deliveryName"));
    }

    @Test
    void processOrder_shouldClearSession_whenValidInput() throws Exception {
        MvcResult result = mockMvc.perform(post("/orders")
                        .param("deliveryName", "John Doe")
                        .param("deliveryStreet", "123 Main St")
                        .param("deliveryCity", "Springfield")
                        .param("deliveryState", "IL")
                        .param("deliveryZip", "62701")
                        .param("ccNumber", "4111111111111111")
                        .param("ccExpiration", "12/25")
                        .param("ccCVV", "123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        // после успешного заказа сессия должна быть очищена от tacoOrder
        assertThat(result.getRequest().getSession().getAttribute("tacoOrder")).isNull();
    }

}