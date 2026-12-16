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
    p.wait_for_selector('#etat:not(.attente)')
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
    # hub : les trois outils, Contrepoint compris (masqué de l'accueil seulement) ; toucher ouvre l'outil
    TOUS = ['saison', 'taches', 'contrepoint']
    assert p.eval_on_selector_all('#hub button', 'b => b.map(x => x.dataset.appli)') == TOUS
    assert p.locator('#hub button[data-appli=taches] svg path').count() > 3
    p.click('#hub button[data-appli=contrepoint]')
    p.wait_for_function("__appels.some(a => a[0] === 'ouvrirOutil' && a[1] === 'contrepoint')")
    # accueil : retirer Saison puis Tâches (plus de « dernière icône » : Officine reste toujours)
    p.click('#outils li:nth-child(1) .bascule')
    p.wait_for_function("__outils[0].visible === false")
    p.wait_for_selector('#toast.vu')
    assert 'Saison\u00a0: icône retirée de l’écran d’accueil' in p.text_content('#toast')
    p.click('#outils li:nth-child(2) .bascule')
    p.wait_for_function("__outils[1].visible === false")
    assert p.eval_on_selector_all('#hub button', 'b => b.map(x => x.dataset.appli)') == TOUS
    p.click('#hub button[data-appli=saison]')
    p.wait_for_function("__appels.some(a => a[0] === 'ouvrirOutil' && a[1] === 'saison')")
    # nouvelle version
    p = page(nav, 57)
    # pendant la recherche, seule la petite icône tourne, jamais la ligne de texte (vu par François le 16/12)
    p.evaluate("__publiee = 58")
    p.click('#verifBtn')
    assert p.evaluate("document.querySelector('#etat').classList.contains('tourne')") is False
    assert p.evaluate("getComputedStyle(document.querySelector('#etat')).animationName") == 'none'
    assert p.locator('#etat svg.tourne').count() == 1
    p.wait_for_selector('#etat.neuf')
    p.evaluate("__publiee = 57")
    p.click('#verifBtn')
    p.wait_for_selector('#etat.neuf')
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
