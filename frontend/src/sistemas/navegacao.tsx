/*
  Os links de dentro de um sistema. A tela escreve "/campanhas/3" e o link sai com o começo do sistema
  em que a pessoa está: "/dnd5e/campanhas/3" ou "/op/campanhas/3". Assim a mesma tela serve aos dois.
*/
/* eslint-disable react-refresh/only-export-components -- o gancho e os links são a mesma coisa */
import { useCallback } from 'react'
import { Link as LinkSimples, Navigate as NavigateSimples, NavLink as NavLinkSimples, useNavigate as useNavigateSimples } from 'react-router'
import type { LinkProps, NavigateOptions, NavigateProps, NavLinkProps } from 'react-router'
import { useBase } from './endereco'

/** Telas que não são de um sistema. */
const DE_TODOS = /^\/(conta|convite|entrar|cadastrar)(\/|$)/

function comBase(base: string, para: string) {
  if (!para.startsWith('/') || DE_TODOS.test(para)) return para
  return para === '/' ? base || '/' : base + para
}

export function Link({ to, ...props }: Omit<LinkProps, 'to'> & { to: string }) {
  return <LinkSimples to={comBase(useBase(), to)} {...props} />
}

export function NavLink({ to, ...props }: Omit<NavLinkProps, 'to'> & { to: string }) {
  return <NavLinkSimples to={comBase(useBase(), to)} {...props} />
}

export function Navigate({ to, ...props }: Omit<NavigateProps, 'to'> & { to: string }) {
  return <NavigateSimples to={comBase(useBase(), to)} {...props} />
}

export function useNavigate() {
  const base = useBase()
  const navegar = useNavigateSimples()
  return useCallback((para: string, opcoes?: NavigateOptions) => void navegar(comBase(base, para), opcoes), [base, navegar])
}
