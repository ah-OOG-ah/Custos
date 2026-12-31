grammar ForgeCfg;
options {
superClass = klaxon.klaxon.custos.grammars.FileParser;
}
@parser::members {
@Override
public void parse() {
    this.file();
}
}

// A comment is potentially multiple lines
fragment WS_NO_NL : [ \t]+ ;
COMMENT : ('#' .*? '\n' WS_NO_NL?)+ ;

// Escaped strings are uoted
ESTR : '"' ('\\'|'\\"'|.)*? '"' ;

fragment DIGIT : [0-9] ;
fragment CHAR : [a-zA-Z\u0080-\u00FF_] ;
// Raw identifiers start with a letter, or are ESTRs
ID : CHAR (CHAR|DIGIT)* ;

// Values start with a '='
BOOL : '=' ('true'|'false') ;
INT : '=' '-'? DIGIT+ ;
DOUBLE : '=' '-'? DIGIT+'.'DIGIT+ ;
// Strings, escaped strings, and string lists are special. They get globbed, and user code can sort them out!
STR : '=' ~[\n]* ;
EMPTY : '=\n' ; // no, I don't know why this doesn't match STR
// These must be fragments, or Bad Things:tm: happen (everything gets globbed as RAW_STR)
fragment RAW_STR : ~[ \t\r\n>]+ ;
fragment WS : [ \r\t\n]+;
STRLS : WS_NO_NL? '<' (WS (RAW_STR|ESTR))* WS? '>';

// Discard further whitespace
FWS : [ \r\t\n]+ -> skip ;

// A config file is made of pieces
file : piece* EOF;

// A piece is a config or group, preceded by comments.
piece : comments? (cfg|group) ;

// This is only separate so it parses in the right order
comments : COMMENT+ ;
// A config is a boolean, int, double, string, or string list
cfg : boolCfg|intCfg|doubleCfg|strCfg|strListCfg|intListCfg;
// A group is a string, wrapping pieces in brackets
group : id groupContent ;
// Split so we exit the group ID before entering the group's content.
// There's gotta be a better way to do this...
groupContent : '{' piece* '}' ;

id : ID|ESTR ;

boolCfg : 'B:' id BOOL ;
intCfg : 'I:' id INT ;
doubleValue : (INT|DOUBLE) ;
doubleCfg : 'D:' id doubleValue ;
// The lexer can't distinguish these, just accept all of them.
strValue : STR|INT|DOUBLE|EMPTY|BOOL ;
strCfg : 'S:' id strValue ;

// List configs take a mutator - replace, append, subtract - iff we're parsing a mutation file.
strListCfg : {isMutator}?  mutator 'S:' id STRLS
           | {!isMutator}? 'S:' id STRLS ;
intListCfg : {isMutator}?  mutator 'I:' id STRLS
           | {!isMutator}? 'I:' id STRLS ;
mutator : '=' | '+' | '-' ;