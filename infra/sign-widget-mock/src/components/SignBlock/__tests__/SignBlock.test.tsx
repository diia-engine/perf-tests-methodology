import React from 'react';
import { shallow } from 'enzyme';

import SignBlock from '../SignBlock';


describe('SignBlock', () => {
  it('should render div with correct id', () => {
    const wrapper = shallow(<SignBlock />);
    expect(wrapper.find('#signBlock').exists()).toBeTruthy();
  });
  it('should simulate click on signInFileInput when signInFileTextField clicked', () => {
    const fn = jest.fn();
    jest.spyOn(React, 'useRef').mockImplementation(() => ({ current: { click: fn } }));
    const wrapper = shallow(<SignBlock />);
    wrapper.find('#signInFileTextField').simulate('click');
    expect(fn).toHaveBeenCalled();
  });
});
