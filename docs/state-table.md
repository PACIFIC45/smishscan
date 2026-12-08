# SmishScan DFA: state table (generated from `DfaBuilder.build(Rules.ALL)`)

15 states (q0 to q14), 22 input symbols, start state q0, six accepting states.

**Alphabet (Σ, 22 symbols):** claim, your, prize, reward, win, a, free, urgent, act, now, account, blocked, locked, suspended, http://, https://, bit.ly/, t.co/, host, .xyz, .top, other

| State | Meaning | Reads → goes to | Accepts |
|---|---|---|---|
| q0 (start) | nothing matched yet | claim → q1; win → q4; act → q7; urgent → q8; account → q9; http://, https:// → q11 | |
| q1 | saw "claim" | your → q2 | |
| q2 | saw "claim your" | prize, reward → q3 | |
| q3 | | absorbing | R1 |
| q4 | saw "win" | a → q5 | |
| q5 | saw "win a" | free → q6 | |
| q6 | | absorbing | R2 |
| q7 | saw "act" | now → q8 | |
| q8 | | absorbing | R3 (also reached from q0 on "urgent") |
| q9 | saw "account" | blocked, locked, suspended → q10 | |
| q10 | | absorbing | R4 |
| q11 | saw http:// or https:// | bit.ly/, t.co/ → q12; host → q13; .xyz, .top → q14 | |
| q12 | | absorbing | R5 |
| q13 | inside the host part(s) | host → q13; .xyz, .top → q14 | |
| q14 | | absorbing | R6 |

**Restart rule.** Any symbol not listed for a state is handled exactly as q0 would handle it. This is why "claim claim your prize" still reaches R1: the second "claim" from q1 goes to q1, the same place q0 sends it. Accepting states are absorbing, so the scan stops at the first match.

**Differences from the current proposal text and Figure 2**

- R5's accepting state is **q12** and the host loop is **q13** (the proposal has them swapped). The DFA itself is the same; only the labels change.
- R4 has three alternatives: blocked, locked, **suspended** (q9 row and the R4 example table).
- Σ has **22** symbols, not 21 (the extra one is `suspended`).

## Raw `describe()` output

```
q0 (start)  claim -> q1; win -> q4; act -> q7; urgent -> q8; account -> q9; http://|https:// -> q11
q1  your -> q2
q2  prize|reward -> q3
q3  *R1 matched, absorbing
q4  a -> q5
q5  free -> q6
q6  *R2 matched, absorbing
q7  now -> q8
q8  *R3 matched, absorbing
q9  blocked|locked|suspended -> q10
q10  *R4 matched, absorbing
q11  bit.ly/|t.co/ -> q12; host -> q13; .xyz|.top -> q14
q12  *R5 matched, absorbing
q13  host -> q13; .xyz|.top -> q14
q14  *R6 matched, absorbing
```
