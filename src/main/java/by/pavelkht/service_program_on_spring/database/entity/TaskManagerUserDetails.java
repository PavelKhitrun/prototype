package by.pavelkht.service_program_on_spring.database.entity;


import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

@Getter
public class TaskManagerUserDetails extends User {
    private final Long id;

    public TaskManagerUserDetails(Long id, String username, String password,
                                  Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.id = id;
    }
}
