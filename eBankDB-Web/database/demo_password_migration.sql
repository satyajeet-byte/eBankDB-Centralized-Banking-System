-- Run after original eBankDB.sql, for disposable demo data only.
USE eBankDB;
UPDATE `User` SET password='pbkdf2$600000$fNL8b/gd1GCyog/tr2xc2A==$z8SAMDrrkEBBRSALpwRJV5gERoBx+VCAYAYESNYhKhk=' WHERE username='cust1' AND BINARY password='pass111';
UPDATE `User` SET password='pbkdf2$600000$sqUKHxi68GZCuv+lSDnNmg==$R2tM21lN+ACr3ZVoc1XTkpClkqYf7j8afn11D3uJFPA=' WHERE username='cust2' AND BINARY password='pass222';
UPDATE `User` SET password='pbkdf2$600000$p87Ryx0DC5cGBe84MCFnkQ==$4r8OGTF39ajmmoD2uqxp+7pl2bpckE7SVU8oLkJj5D4=' WHERE username='cust3' AND BINARY password='pass333';
UPDATE `User` SET password='pbkdf2$600000$2EynRcDpyEbEGI7up6ZIPg==$+4Dl5zHjAXLFwHRmnkPXi+W4k4CpPeyyJD2RB+DIhKA=' WHERE username='emp1' AND BINARY password='pass444';
UPDATE `User` SET password='pbkdf2$600000$o1kfhU6mOifBfxBZa3jbxg==$DLf79Tn8j1ISyeVrhIbd/8WSswIzQdjZrLI9vt/v4bU=' WHERE username='mgr1' AND BINARY password='pass555';
UPDATE `User` SET password='pbkdf2$600000$3Kti2y+o9VbvecVV2NeVWg==$cHNW+sxbn8NDquH+rvHFaygbljKc11vxIjJpfh+YMNk=' WHERE username='mgr2' AND BINARY password='pass666';
