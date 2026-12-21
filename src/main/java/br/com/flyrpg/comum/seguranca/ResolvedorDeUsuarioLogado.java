package br.com.flyrpg.comum.seguranca;

import org.springframework.core.MethodParameter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/** Ensina o Spring a preencher parâmetros do tipo UsuarioLogado a partir do token. */
@Component
class ResolvedorDeUsuarioLogado implements HandlerMethodArgumentResolver {

    @Override
    public boolean supportsParameter(MethodParameter parametro) {
        return parametro.getParameterType() == UsuarioLogado.class;
    }

    @Override
    public UsuarioLogado resolveArgument(MethodParameter parametro, ModelAndViewContainer modelo,
                                         NativeWebRequest requisicao, WebDataBinderFactory binder) {
        Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao instanceof JwtAuthenticationToken token) {
            return new UsuarioLogado(Long.parseLong(token.getToken().getSubject()));
        }
        // Só acontece se a rota foi liberada sem login na ConfiguracaoDeSeguranca por engano
        throw new IllegalStateException("Rota sem login pedindo o usuário logado");
    }
}
