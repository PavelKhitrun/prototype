package by.pavelkht.service_program_on_spring.service;

import by.pavelkht.service_program_on_spring.database.entity.Cart;
import by.pavelkht.service_program_on_spring.database.entity.Part;
import by.pavelkht.service_program_on_spring.database.entity.User;
import by.pavelkht.service_program_on_spring.database.repository.CartRepository;
import by.pavelkht.service_program_on_spring.database.repository.PartRepository;
import by.pavelkht.service_program_on_spring.database.repository.UserRepository;
import by.pavelkht.service_program_on_spring.dto.CartDto;
import by.pavelkht.service_program_on_spring.dto.CartItemDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Сервис по работе с корзиной пользователя
 **/

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final PartRepository partRepository;

    public Optional<CartDto> getCartByUserId(Long userId){
        //Получить корзину по id пользователя
        List<Cart> cartList = cartRepository.findByUserIdOrderByIdAsc(userId);

        // Получить List<CartItemDto> и общую сумму всех товаров в корзине
        List<CartItemDto>  cartItemDtoList = new ArrayList<>();
        BigDecimal totalCartPrice = new BigDecimal("0.0");

        for (Cart cart : cartList) {
            Part part = cart.getPart();
            BigDecimal totalPrice = part.getPrice().multiply(new BigDecimal(cart.getQuantity()));
            totalCartPrice = totalCartPrice.add(totalPrice);
            cartItemDtoList.add(new CartItemDto(
                    part.getId(),
                    part.getArticle(),
                    part.getName(),
                    part.getPrice(),
                    cart.getQuantity(),
                    totalPrice
            ));
        }

        //Добавить cartItemDtoList в корзину пользователя
        return Optional.of(new CartDto(userId, totalCartPrice, cartItemDtoList));
    }

    public void addToCart(Long userId, Long partId){
        // Данный метод добавляет запчасть в корзину, или увеличивает кол-во запчасти ранее добавленной
        Cart positionInCart = cartRepository.findByUserIdAndPartId(userId, partId);
        if(positionInCart != null){
            int quantity = positionInCart.getQuantity();
            positionInCart.setQuantity(quantity+1);
            cartRepository.save(positionInCart);
        } else {
            User user = userRepository.findById(userId).orElseThrow();
            Part part = partRepository.findById(partId).orElseThrow();
            var cart = Cart.builder()
                    .user(user)
                    .part(part)
                    .quantity(1)
                    .build();
            cartRepository.save(cart);
        }
    }

    public void decreaseToCart(Long userId, Long partId){
        //Данный метод уменьшает кол-во выбранной позиции в корзине, или удаляет корзины полностью
        Cart positionInCart = cartRepository.findByUserIdAndPartId(userId, partId);
        if(positionInCart != null){
            int quantity = positionInCart.getQuantity();
            if(quantity > 1){
                positionInCart.setQuantity(quantity-1);
                cartRepository.save(positionInCart);
            }
            if (quantity == 1){
                cartRepository.deleteById(positionInCart.getId());
            }
        }
    }

    public void deletePositionToCart(Long userId, Long partId){
        // Данный метод удаляет выбранную позицию из корзины.
        Cart positionInCart = cartRepository.findByUserIdAndPartId(userId, partId);
        if(positionInCart != null){
            cartRepository.deleteById(positionInCart.getId());
        }
    }
}
