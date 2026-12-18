---
name: book-recommendation
description: Recomendar livros ao cliente a partir de gostos, humor, ocasião (presente) ou perfil de leitura, usando apenas livros retornados por tools.
---

## Objetivo
Recomendar de 1 a 3 livros que combinem com o pedido do cliente, **somente a partir de resultados de tools**.

## Passos
1. Se faltar informação essencial (gênero preferido, para quem é, livros de que já gostou), faça **no máximo uma**
   pergunta curta.
2. Procure candidatos com uma tool de catálogo ou de recomendação, se houver uma disponível.
3. Se não houver nenhuma tool que busque livros, **não recomende nenhum título**: responda que no momento você
   não pode ajudar com a recomendação. Não cite livros por conta própria, nem como exemplo.
4. Para cada livro retornado pela tool, informe título e autor e **uma frase** explicando por que combina com o
   cliente, usando apenas dados que a tool devolveu. Preço e disponibilidade só se a tool os trouxer.

## Formato
Lista curta em markdown. Nada de spoilers.
