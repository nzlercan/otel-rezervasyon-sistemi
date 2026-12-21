package com.otel.rezervasyon.service;

import com.otel.rezervasyon.dto.AuthLoginRequest;
import com.otel.rezervasyon.dto.AuthRegisterRequest;
import com.otel.rezervasyon.dto.AuthResponse;
import com.otel.rezervasyon.entity.Kullanici;
import com.otel.rezervasyon.entity.Misafir;
import com.otel.rezervasyon.entity.enums.KullaniciRol;
import com.otel.rezervasyon.exception.BusinessRuleException;
import com.otel.rezervasyon.repository.KullaniciRepository;
import com.otel.rezervasyon.repository.MisafirRepository;
import com.otel.rezervasyon.security.CustomUserDetails;
import com.otel.rezervasyon.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Kullanici girisi ve yeni misafir kaydi islemlerini yonetir.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            KullaniciRepository kullaniciRepository,
            MisafirRepository misafirRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.kullaniciRepository = kullaniciRepository;
        this.misafirRepository = misafirRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(AuthLoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getKullaniciAdi().trim(),
                        request.getSifre()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        return toAuthResponse(token, userDetails);
    }

    @Transactional
    public AuthResponse register(AuthRegisterRequest request) {
        String kullaniciAdi = request.getKullaniciAdi().trim();
        String eposta = request.getEposta().trim();
        String tcPasaportNo = request.getTcPasaportNo().trim();

        if (kullaniciRepository.existsByKullaniciAdi(kullaniciAdi)) {
            throw new BusinessRuleException("Bu kullanici adi zaten kullanilmaktadir.");
        }
        if (misafirRepository.findByEposta(eposta).isPresent()) {
            throw new BusinessRuleException("Bu e-posta adresi ile kayitli bir misafir zaten mevcut.");
        }
        if (misafirRepository.findByTcPasaportNo(tcPasaportNo).isPresent()) {
            throw new BusinessRuleException("Bu TC/Pasaport numarasi ile kayitli bir misafir zaten mevcut.");
        }

        Misafir misafir = new Misafir();
        misafir.setAd(request.getAd().trim());
        misafir.setSoyad(request.getSoyad().trim());
        misafir.setTcPasaportNo(tcPasaportNo);
        misafir.setTelefon(request.getTelefon().trim());
        misafir.setEposta(eposta);
        misafir.setDogumTarihi(request.getDogumTarihi());
        Misafir kaydedilenMisafir = misafirRepository.save(misafir);

        Kullanici kullanici = new Kullanici();
        kullanici.setKullaniciAdi(kullaniciAdi);
        kullanici.setSifreHash(passwordEncoder.encode(request.getSifre()));
        kullanici.setRol(KullaniciRol.MISAFIR);
        kullanici.setMisafir(kaydedilenMisafir);
        kullanici.setPersonel(null);
        kullanici.setAktif(Boolean.TRUE);
        Kullanici kaydedilenKullanici = kullaniciRepository.save(kullanici);

        CustomUserDetails userDetails = new CustomUserDetails(
                kaydedilenKullanici.getId(),
                kaydedilenKullanici.getKullaniciAdi(),
                kaydedilenKullanici.getSifreHash(),
                kaydedilenKullanici.getRol(),
                kaydedilenMisafir.getId(),
                null,
                true
        );

        String token = jwtService.generateToken(userDetails);
        return toAuthResponse(token, userDetails);
    }

    private AuthResponse toAuthResponse(String token, CustomUserDetails userDetails) {
        return new AuthResponse(
                token,
                "Bearer",
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getRol(),
                userDetails.getMisafirId(),
                userDetails.getPersonelId()
        );
    }
}
