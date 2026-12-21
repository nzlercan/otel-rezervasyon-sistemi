package com.otel.rezervasyon.security;

import com.otel.rezervasyon.entity.enums.KullaniciRol;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Spring Security oturumu icin veritabani kullanicisinin kimlik, rol ve kisi ID bilgilerini tasir.
 */
public class CustomUserDetails implements UserDetails {

    private final Integer id;
    private final String kullaniciAdi;
    private final String sifreHash;
    private final KullaniciRol rol;
    private final Integer misafirId;
    private final Integer personelId;
    private final boolean aktif;

    public CustomUserDetails(
            Integer id,
            String kullaniciAdi,
            String sifreHash,
            KullaniciRol rol,
            Integer misafirId,
            Integer personelId,
            boolean aktif
    ) {
        this.id = id;
        this.kullaniciAdi = kullaniciAdi;
        this.sifreHash = sifreHash;
        this.rol = rol;
        this.misafirId = misafirId;
        this.personelId = personelId;
        this.aktif = aktif;
    }

    public Integer getId() {
        return id;
    }

    public KullaniciRol getRol() {
        return rol;
    }

    public Integer getMisafirId() {
        return misafirId;
    }

    public Integer getPersonelId() {
        return personelId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return sifreHash;
    }

    @Override
    public String getUsername() {
        return kullaniciAdi;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return aktif;
    }
}
