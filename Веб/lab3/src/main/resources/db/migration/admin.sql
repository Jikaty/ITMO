update app_user
set password_hash = 'disabled'
where username = 'admin'
  and role = 'ADMIN'
  and password_hash = 'pbkdf2$120000$bGFiMy1hZG1pbg==$8H6WtmAFWb+ySiRU/LnLBDKCqhbGi2MkfNDSOiOsVQg=';
