%{
#include <iostream>
#include <complex>
#include <variant> 
#include <string>
#include <unordered_map>
using namespace std;
typedef variant <complex<double>, string> Val;
int yylex(void);
#define YYSTYPE Val
int yyerror(const char*);
unordered_map <string , complex<double> > dico;
%}
%error-verbose
%token NB
%token EOL
%token MODULE
%token EXP
%token VAR
%token DISPLAY
%left MODULE
%left '+' '-'
%left '*' '/'
%left NEG
%%
input:
| input ligne
;
ligne: expr EOL { cout << get<complex<double>>($1) << endl; }
| VAR '=' expr EOL {
    dico[get<string>($1)] = get<complex<double>>($3);
    cout << dico[get<string>($1)] << endl;
}
| DISPLAY VAR EOL {
    auto it = dico.find(get<string>($2));
    if (it == dico.end()) yyerror("variable non initialisee");
    else cout << it->second << endl;
}
| EOL { }
;
expr: NB { $$ = get<complex<double>>($1); }
| VAR {
    auto it = dico.find(get<string>($1));
    if (it == dico.end()) { yyerror("variable non initialisee"); $$ = complex<double>(0, 0); }
    else $$ = it->second;
}
| expr '+' expr { $$ = get<complex<double>>($1) + get<complex<double>>($3); }
| expr '-' expr { $$ = get<complex<double>>($1) - get<complex<double>>($3); }
| expr '*' expr { $$ = get<complex<double>>($1) * get<complex<double>>($3); }
| expr '/' expr { $$ = get<complex<double>>($1) / get<complex<double>>($3); }
| '-' expr %prec NEG { $$ = -get<complex<double>>($2); }
| MODULE expr { $$ = complex<double>(abs(get<complex<double>>($2)), 0); }
| EXP '(' expr ')' { $$ = exp(get<complex<double>>($3)); }
| '(' expr ')' { $$ = get<complex<double>>($2); }
;
%%
#include "lex.yy.c"
int main()
{
    return yyparse();
}
int yyerror(const char *s)
{
    cerr << "Erreur: " << s << endl;
    return 0;
}
