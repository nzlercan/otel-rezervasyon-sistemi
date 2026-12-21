package com.otel.rezervasyon.security;

import com.otel.rezervasyon.entity.Kullanici;
import com.otel.rezervasyon.repository.KullaniciRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kullanici adina gore veritabanindan kullanici kaydini yukler.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final KullaniciRepository kullaniciRepository;

    public CustomUserDetailsService(KullaniciRepository kullaniciRepository) {
        this.kullaniciRepository = kullaniciRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Kullanici kullanici = kullaniciRepository.findByKullaniciAdi(username)
                .orElseThrow(() -> new UsernameNotFoundException("Kullanici bulunamadi: " + username));

        Integer misafirId = kullanici.getMisafir() != null ? kullanici.getMisafir().getId() : null;
        Integer personelId = kullanici.getPersonel() != null ? kullanici.getPersonel().getId() : null;

        return new CustomUserDetails(
                kullanici.getId(),
                kullanici.getKullaniciAdi(),
                kullanici.getSifreHash(),
                kullanici.getRol(),
                misafirId,
                personelId,
                Boolean.TRUE.equals(kullanici.getAktif())
        );
    }
}
