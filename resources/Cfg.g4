grammar Cfg;

// An identifier is an alphabetical string.
ID : [a-zA-Z]+ ;
// A raw string value is wrapped in non-escaped double uotes and does not contain newlines.
STR : '"' (ESC|.)*? '"';
// but we also need to escape backslashes now. Also, this is a fragment because it shouldn't be global.
fragment ESC : '\\"' | '\\\\' ;

// Finally, strip whitespace
WS : [ \n\r\t]+ -> skip ;

// A config file is a series of configs and config groups.
file : (cfg|group)* EOF ;

// A string config is a mutator, string type, an identifier, and a string value.
strCfg : mutator 'S:' ID '=' STR;
// A string list config is a mutator, string type, and identifier, and a list of string values.
strListCfg : mutator 'S:' ID '=' '{' (STR (',' STR)*)? '}';

// A config is a string or string list config
cfg : strCfg | strListCfg;

// A group is an identifier and braces, wrapping other configs or groups.
group : ID '{' (cfg|group)* '}' ;

// A mutator can be appending, replacing, or subtracting.
mutator : '+' | '=' | '-' ;
