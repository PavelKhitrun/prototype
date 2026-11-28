package by.pavelkht.service_program_on_spring.mapper;

import by.pavelkht.service_program_on_spring.database.entity.User;
import by.pavelkht.service_program_on_spring.dto.UserProfileDto;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class UserProfileMapper implements Mapper<UserProfileDto, User>{
    @Override
    public UserProfileDto mapFrom(User user) {
        return UserProfileDto
                .builder()
                .id(user.getId())
                .name(user.getName())
                .inn(user.getInn())
                .kpp(user.getKpp())
                .legalAddress(user.getLegalAddress())
                .email(user.getEmail())
                .phone(user.getPhone())
                .login(user.getLogin())
                .build();
    }
}
