import React, { Component } from 'react';
import './App.css';
import Home from './Home';
import { BrowserRouter as Router, Route, Switch } from 'react-router-dom';
import GroupList from './GroupList';
import GroupEdit from "./GroupEdit";
import GroupView from "./GroupView";
import AddExpense from "./AddExpense";
import EditExpense from "./EditExpense";

class App extends Component {
  render() {
    return (
        <Router>
          <Switch>
            <Route path='/' exact={true} component={Home}/>
            <Route path='/groups' exact={true} component={GroupList}/>
            <Route path='/groups/:id' component={GroupEdit}/>
            <Route path='/groupsOverview/:id' component={GroupView}/>
            <Route path="/groupsAddExpense/:id" component={AddExpense} />
            <Route path="/expensesEdit/:id" component={EditExpense} />
          </Switch>
        </Router>
    )
  }
}

export default App;