grammar SUTxt;
options {
superClass = klaxon.klaxon.custos.grammars.FileParser;
}
@parser::members {
@Override
public void parse() {
    this.file();
}
}

HEADER : '[' [a-z]* ']' ;
KEY : [a-z_.]+ ;
VALUE : ': ' ~[\n]* ;

// Comments start with //, and may extend across multiple lines
fragment WS_NO_NL : [ \t]+ ;
COMMENT : (WS_NO_NL? '//' .*? '\n')+ ;

// Discard whitespace
WS : [ \r\t\n]+ -> skip ;

// A file is made of groups.
file : group* EOF ;

// A group is a header, followed by properties, possibly preceded by comments
group: groupHeader property*;
groupHeader : COMMENT* HEADER ;
property: COMMENT* KEY VALUE;
