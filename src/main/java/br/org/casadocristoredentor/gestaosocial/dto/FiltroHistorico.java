package br.org.casadocristoredentor.gestaosocial.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** Filtros opcionais da consulta de histórico de frequência. */
public class FiltroHistorico {

    private String nome;
    private Long projetoId;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate inicio;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fim;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Long getProjetoId() { return projetoId; }
    public void setProjetoId(Long projetoId) { this.projetoId = projetoId; }
    public LocalDate getInicio() { return inicio; }
    public void setInicio(LocalDate inicio) { this.inicio = inicio; }
    public LocalDate getFim() { return fim; }
    public void setFim(LocalDate fim) { this.fim = fim; }
}
