package org.bcbg.zull.resources;

import org.bcbg.zull.entity.EquipoAutorizado;
import org.bcbg.zull.entity.Usuario;
import org.bcbg.zull.repository.EquipoAutorizadoRepository;
import org.bcbg.zull.security.JwtUserDetailsService;
import org.bcbg.zull.service.JwtDesk;
import org.bcbg.zull.service.JwtRequest;
import org.bcbg.zull.service.JwtResponse;
import org.bcbg.zull.service.UsuarioService;
import org.bcbg.zull.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
public class JwtAuthenticationResource {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private JwtUserDetailsService userDetailsService;
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private EquipoAutorizadoRepository equipoRepository;

    @RequestMapping(value = "/authenticate", method = RequestMethod.POST)
    public ResponseEntity<?> createAuthenticationToken(@RequestBody JwtRequest authenticationRequest) {
        final UserDetails userDetails = userDetailsService
                .loadUserByUsername(authenticationRequest.getUsername());
        return ResponseEntity.ok(new JwtResponse(jwtTokenUtil.generateToken(userDetails)));
    }

    @RequestMapping(value = "/authenticateDesk", method = RequestMethod.POST)
    public ResponseEntity<?> createAuthenticationTokenDesk(@RequestBody JwtRequest authenticationRequest) {
        final UserDetails userDetails = userDetailsService
                .loadUserByUsername(authenticationRequest.getUsername());
        Usuario u = usuarioService.consultarUsuario(authenticationRequest.getUsername());
        JwtDesk jwtDesk = new JwtDesk(jwtTokenUtil.generateToken(userDetails), u.getId(), u.getUsuarioNombre(), u.getNombreUsuario());

        return ResponseEntity.ok(jwtDesk);
    }

    @RequestMapping(value = "/consultaEquipo", method = RequestMethod.POST)
    public ResponseEntity<?> consultaEquipoAutorizado(@RequestBody JwtRequest ip) {
        System.out.println("ip: " + ip.getUsername());
        EquipoAutorizado e = equipoRepository.findFirstByIpOrderByIdDesc(ip.getUsername());

        return ResponseEntity.ok(e);
    }

    private void authenticate(String username, String password) throws Exception {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        } catch (DisabledException e) {
            throw new Exception("USER_DISABLED", e);
        } catch (BadCredentialsException e) {
            throw new Exception("INVALID_CREDENTIALS", e);
        }
    }
}
