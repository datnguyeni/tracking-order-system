package vn.order_tracking.config;

import java.util.UUID;
import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class AppUserDetails extends User {

    private final UUID userId;
    // lay id cho audit
    public AppUserDetails(
            UUID userId,
            String email,
            String password,
            Collection<? extends GrantedAuthority> authorities) {

        super(email, password, authorities);
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
