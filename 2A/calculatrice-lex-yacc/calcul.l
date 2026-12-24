%{
#include <iostream>
#include <complex>
#include <cstdlib>
#include <variant> 
#include <string>
using namespace std;
%}
%option noyywrap nounput batch

chiffre [0-9]
frac \.{chiffre}+
nb ({chiffre}+{frac}?)|{frac}
nb_i {nb}i

%%
[ \t]+ { }
{nb_i} {
    yylval = complex<double>(0, atof(yytext));
    return NB;
}
i {
    yylval = complex<double>(0, 1);
    return NB;
}
{nb} {
    yylval = complex<double>(atof(yytext), 0);
    return NB;
}
"module" { return MODULE; }
"e" { return EXP; }
"display" { return DISPLAY; }
[a-zA-Z_]+ { yylval = string(yytext); return VAR; }
\n { return EOL; }
. { return yytext[0]; }
%%
