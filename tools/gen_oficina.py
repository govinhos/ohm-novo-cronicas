#!/usr/bin/env python3
"""Ícones e modelos dos materiais e das peças de oficina (orientação 024, 03-Oficina).

Uso: python3 tools/gen_oficina.py   (escreve em src/main/resources/assets/ohm; não toca nas outras texturas)
Silhuetas diferentes entre si e longe dos sinais de golpe: nada em azul, vermelho ou âmbar puros.
"""
import json
import pathlib

from PIL import Image

A = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/ohm"

ICONS = {
    # presa curva, com a raiz escura
    "presa_javali": ({"a": "#5C4A38", "b": "#C9B892", "c": "#EFE4C6", "d": "#3B2E26"}, [
        "................", "............aa..", "...........aca..", "..........abca..", "..........abca..", ".........abcca..",
        "........abbca...", ".......abbcca...", "......abbcca....", "....aabbcca.....", "...dabbcca......", "..ddddaaa.......",
        "..dddd..........", "...dd..........."]),
    # pena longa, lâmina de um lado
    "pena_garca": ({"a": "#2F3B40", "b": "#7E919A", "c": "#C6D2D4", "d": "#E9E2CC"}, [
        "............aa..", "...........aca..", "..........abca..", ".........abbda..", "........abbdca..", ".......abbdca...",
        "......abbdcca...", ".....abbdcca....", "....abbdcca.....", "....abdcca......", "....adcca.......", "....daaa........",
        "...d............", "..d.............", ".d.............."]),
    # lasca fina e reta
    "lasca_bico": ({"a": "#2B2A2E", "b": "#6D665C", "c": "#B9AC90", "d": "#E8DDC0"}, [
        "................", ".............a..", "............ada.", "...........adca.", "..........adca..", ".........adcba..",
        "........adcba...", ".......adccba...", "......adccba....", ".....adccba.....", "....abccba......", "....abbba.......",
        ".....aaa........"]),
    # escama batida, com pátina
    "placa_cobre": ({"a": "#4A2A1E", "b": "#9C5B3A", "c": "#C98A5C", "d": "#5E9A86", "e": "#83BBA4"}, [
        "................", "................", "...aaaaaaaa.....", "..abccccccba....", "..abcbbbbcba....", "..abcbddbbcba...",
        "..abbbdeedbba...", "...abbdeedbba...", "...abbbddbbba...", "....abbbbbbba...", ".....abbbbba....", "......aaaaa....."]),
    # estilhaço do que ecoava: três pontas soltas
    "fragmento_eco": ({"a": "#2A2233", "b": "#6E5A8A", "c": "#A58AF0", "d": "#E8E0FF"}, [
        "................", ".....a..........", "....aba.........", "....abca....a...", "...abdca...aba..", "...abcca..abca..",
        "....abca..acda..", "....aba...abca..", ".....a.....aba..", ".......aa...a...", "......abba......", ".....abdcba.....",
        "......abca......", ".......aa......."]),
    # eixo de roda com cubo e dentes
    "eixo_acude": ({"a": "#241E1B", "b": "#6B4A33", "c": "#8E6B48", "d": "#7D8589", "e": "#B7BEBF"}, [
        "................", "............aa..", "...........adea.", "..........adea..", "......aa.abba...", ".....adea.ba....",
        "....adeeacba....", ".....aeeda......", ".....abeeda.....", "....abcaeda.....", "...abca.aa......", "..adba..........",
        ".adea...........", ".aea............", "..a............."]),
    # fatia de bronze com a borda de sino
    "bronze_afinado": ({"a": "#33241A", "b": "#7A5A34", "c": "#A98149", "d": "#D3B277", "e": "#EFE0B4"}, [
        "................", "................", ".......aa.......", "......adda......", ".....adecba.....", ".....adccba.....",
        "....adeccba.....", "....adcccba.....", "....adcccbba....", "...adeccccba....", "...adccccccba...", "..abbbbbbbbbba..",
        "..aaaaaaaaaaaa.."]),
    # palmilha
    "sola_abafada": ({"a": "#2E2622", "b": "#6A4F3C", "c": "#A06D7C", "d": "#C7869E"}, [
        "................", "......aaaa......", ".....abbbba.....", ".....abcdba.....", ".....abddba.....", ".....abcdba.....",
        "......abba......", "......abba......", "......abba......", ".....abbbba.....", ".....abcdba.....", ".....abddba.....",
        ".....abcdba.....", "......abba......", ".......aa......."]),
    # gancho de presa num cabo
    "gancho_raizes": ({"a": "#3B2E26", "b": "#7A5638", "c": "#C9B892", "d": "#EFE4C6", "e": "#78858B"}, [
        "................", ".....ccdda......", "....cc..cda.....", "....c....cda....", "..........da....", "..........ea....",
        ".........eb.....", "........ab......", ".......ab.......", "......ab........", ".....ab.........", "....ab..........",
        "...ab...........", "..ab............", "..a............."]),
    # membrana esticada num aro
    "isca_sonora": ({"a": "#3B2E26", "b": "#7A5638", "c": "#8A4A62", "d": "#C7869E", "e": "#E8B8C8"}, [
        "................", "................", ".....aaaaa......", "....abbbbba.....", "...abcccccba....", "..abcddeddcba...",
        "..abcdeeedcba...", "..abcddeddcba...", "...abcccccba....", "....abbbbba.....", ".....aaaaa......", ".......b........",
        ".......b........", "......bbb......."]),
}


def main():
    for name, (pal, rows) in ICONS.items():
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch in pal:
                    h = pal[ch].lstrip("#")
                    img.putpixel((x, y), (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255))
        img.save(A / f"textures/item/{name}.png")
        (A / f"models/item/{name}.json").write_text(
            json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"ohm:item/{name}"}}, indent=1), encoding="utf-8")


main()
