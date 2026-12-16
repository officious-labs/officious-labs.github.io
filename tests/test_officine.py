"""Page de l'icône « Officine » (officine/index.html) avec un faux Compagnon : versions, mise à jour, outils affichés.
Lancer : python3 tests/test_officine.py [dossier-des-captures]"""
import pathlib, sys
from playwright.sync_api import sync_playwright

PAGE = (pathlib.Path(__file__).resolve().parent.parent / 'officine' / 'index.html').as_uri()
CAPT = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else None

FAUX = """
window.__appels = [];
window.__publiee = %s;
window.__outils = [{appli:'saison',titre:'Saison',visible:true,ici:false},{appli:'taches',titre:'Tâches',visible:true,ici:false},
                   {appli:'contrepoint',titre:'Contrepoint',visible:false,ici:false}];
window.Compagnon = { request(id, m, arg) {
  __appels.push([m, arg]);
  const r = (ok, v) => setTimeout(() => compagnonReply(id, ok, v), 30);
  if (m === 'version') return r(true, '53');
  if (m === 'versionNom') return r(true, '3.0.53');
  if (m === 'checkUpdate') return __publiee === null ? r(false, 'reseau:pas de réseau') : r(true, String(__publiee));
  if (m === 'outils') return r(true, JSON.stringify(__outils));
  if (m === 'afficherOutil') {
    const o = JSON.parse(arg), t = __outils.find(x => x.appli === o.appli);
    if (!o.visible && __outils.filter(x => x.visible).length <= 1) return r(false, 'il faut garder au moins une icône');
    t.visible = o.visible; return r(true, '');
  }
  if (m === 'update') return r(true, '');
  if (m === 'ouvrirOutil') return r(true, '');
  if (m === 'haptic') return r(true, '');
  r(false, 'méthode inconnue : ' + m);
}};
"""

def page(nav, publiee, sombre=False):
    p = nav.new_page(viewport={'width': 400, 'height': 820}, device_scale_factor=2 if CAPT else 1,
                     color_scheme='dark' if sombre else 'light')
    p.add_init_script(FAUX % ('null' if publiee is None else publiee))
    p.goto(PAGE)
    p.wait_for_selector('#etat:not(.tourne)')
    p.wait_for_selector('#outils li')
    return p

with sync_playwright() as pw:
    nav = pw.chromium.launch()
    # à jour
    p = page(nav, 53)
    assert p.text_content('#installee') == '3.0.53'
    assert p.text_content('#publiee') == '3.0.53'
    assert 'à jour' in p.text_content('#etat'), p.text_content('#etat')
    assert p.is_hidden('#majBtn')
    if CAPT: p.screenshot(path=str(CAPT / 'officine-a-jour.png'))
    # hub : Saison et Tâches, pas Contrepoint (masqué) ; toucher ouvre l'outil
    assert p.eval_on_selector_all('#hub button', 'b => b.map(x => x.dataset.appli)') == ['saison', 'taches']
    assert p.locator('#hub button[data-appli=taches] svg path').count() > 3
    p.click('#hub button[data-appli=taches]')
    p.wait_for_function("__appels.some(a => a[0] === 'ouvrirOutil' && a[1] === 'taches')")
    # outils : masquer Saison, puis Tâches refusé (dernière icône)
    p.click('#outils li:nth-child(1) .bascule')
    p.wait_for_function("__outils[0].visible === false")
    p.wait_for_selector('#toast.vu')
    assert ' : icône masquée' in p.text_content('#toast')
    assert p.is_disabled('#outils li:nth-child(2) input'), 'la dernière icône visible doit être grisée'
    assert 'dernière icône' in p.text_content('#outils li:nth-child(2)')
    p.click('#outils li:nth-child(3) .bascule')
    p.wait_for_function("__outils[2].visible === true")
    p.wait_for_function("!document.querySelector('#outils li:nth-child(2) input').disabled")
    assert not p.is_disabled('#outils li:nth-child(2) input')
    assert p.eval_on_selector_all('#hub button', 'b => b.map(x => x.dataset.appli)') == ['taches', 'contrepoint']
    # nouvelle version
    p = page(nav, 57)
    assert p.text_content('#publiee') == '3.0.57'
    assert 'Nouvelle version : 3.0.57' in p.text_content('#etat')
    assert p.is_visible('#majBtn')
    if CAPT: p.screenshot(path=str(CAPT / 'officine-nouvelle.png'))
    p.click('#majBtn')
    p.wait_for_function("__appels.some(a => a[0] === 'update')")
    p.wait_for_selector('#etat.ok')
    # sans réseau, en sombre
    p = page(nav, None, sombre=True)
    assert 'Vérification impossible : pas de réseau' in p.text_content('#etat')
    if CAPT: p.screenshot(path=str(CAPT / 'officine-sombre-erreur.png'))
    # aucun appel à OneDrive
    p = page(nav, 53)
    meth = {a[0] for a in p.evaluate('__appels')}
    assert not meth & {'read', 'write', 'spRead', 'spWrite', 'spCreate', 'spList', 'spLogin', 'spUpload'}, meth
    # hors du Compagnon
    q = nav.new_page()
    q.goto(PAGE)
    assert q.is_visible('#ailleurs') and q.is_hidden('#contenu')
    nav.close()
print('test_officine : ok')
