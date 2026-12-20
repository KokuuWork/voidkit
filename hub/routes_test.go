package main

import (
	"net/http"
	"net/http/httptest"
	"strings"
	"sync/atomic"
	"testing"
	"time"
)

func TestDisabledServerAndDeleteMethod(t *testing.T) {
	store, err := OpenStore(t.TempDir())
	if err != nil {
		t.Fatal(err)
	}
	var calls atomic.Int32
	srv := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { calls.Add(1) }))
	defer srv.Close()
	agent := NewAgentClient(time.Second)
	h := NewHub(store, agent, NewPoller(store, agent, time.Minute, time.Second), webAssets).Handler()
	req := func(method, path, body string, want int) {
		t.Helper()
		r := httptest.NewRequest(method, "/hub/api/servers"+path, strings.NewReader(body))
		r.Header.Set("X-Hub-Token", store.Token())
		w := httptest.NewRecorder()
		h.ServeHTTP(w, r)
		if w.Code != want {
			t.Fatalf("status %d, want %d: %s", w.Code, want, w.Body.String())
		}
	}
	req("POST", "", `{"name":"local","api":"`+srv.URL+`","token":"test-token-local","enabled":false}`, 200)
	servers := store.Servers()
	if len(servers) != 1 || servers[0].Enabled || calls.Load() != 0 {
		t.Fatal("disabled server was activated")
	}
	id := servers[0].ID
	req("GET", "/"+id+"/delete", "", 405)
	if len(store.Servers()) != 1 {
		t.Fatal("GET removed a server")
	}
	req("POST", "", strings.Repeat("x", maxBodySize+1), 413)
	req("POST", "/"+id+"/delete", "", 200)
	if len(store.Servers()) != 0 {
		t.Fatal("server not removed")
	}
}
