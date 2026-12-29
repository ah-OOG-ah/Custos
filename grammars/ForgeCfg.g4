grammar ForgeCfg;
@parser::members {
public boolean isMutator = false;
}

// A comment is potentially multiple lines
fragment WS_NO_NL : [ \t]+ ;
COMMENT : ('#' .*? '\n' WS_NO_NL?)+ ;

fragment DIGIT : [0-9] ;
fragment CHAR : [a-zA-Z\u0080-\u00FF_] ;
// Identifiers start with a letter
ID : CHAR (CHAR|DIGIT)* ;

// Escaped strings are uoted
ESTR : '"' ('\\'|'\\"'|.)*? '"' ;

// Values start with a '='
BOOL : '=' ('true'|'false') ;
INT : '=' '-'? DIGIT+ ;
// Strings may not start with {, as that is ambiguous with string lists.
STR : '=' (~[{\n]~[\n]*)?|ESTR;

// Finally: string lists. aaaaa
fragment RAW_STR : ~[ \t\r\n},]+ ;
fragment WS : [ \r\t\n]+;
STRLS : '=' WS? '{' (WS? (RAW_STR|ESTR) (WS? ',' WS? (RAW_STR|ESTR))* )? WS? '}' ;

// Discard further whitespace
FWS : [ \r\t\n]+ -> skip ;

// A config file is made of pieces
file : piece* EOF;

// A piece is a config or group, preceded by comments.
piece : comments? (cfg|group) ;

// This is only separate so it parses in the right order
comments : COMMENT+ ;
// A config is a boolean, int, string, or string list
cfg : boolCfg|intCfg|strCfg|strListCfg;
// A group is a string, wrapping pieces in brackets
group : (ESTR|ID) '{' piece* '}' ;

boolCfg : 'B:' ID BOOL ;
intCfg : 'I:' ID INT ;
// The lexer can't distinguish these two, just accept either.
strCfg : 'S:' ID (STR|INT) ;

// String list configs take a mutator - replace, append, subtract - iff we're parsing a mutation file.
strListCfg : {isMutator}?  mutator 'S:' ID STRLS
           | {!isMutator}? 'S:' ID STRLS ;
mutator : '=' | '+' | '-' ;